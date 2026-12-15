package com.tlatronik.caffeinate.tile

import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.tlatronik.caffeinate.data.KeepAwakeOptions
import com.tlatronik.caffeinate.ui.KeepAwakeActivity

private const val RESOURCES_VERSION = "1"

class CaffeinateTileService : TileService() {

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest,
    ): ListenableFuture<TileBuilders.Tile> {
        val tile = TileBuilders.Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setTileTimeline(TimelineBuilders.Timeline.fromLayoutElement(buildRoot()))
            .build()
        return Futures.immediateFuture(tile)
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest,
    ): ListenableFuture<ResourceBuilders.Resources> =
        Futures.immediateFuture(
            ResourceBuilders.Resources.Builder().setVersion(RESOURCES_VERSION).build(),
        )

    private fun buildRoot(): LayoutElementBuilders.LayoutElement {
        val columns = KeepAwakeOptions.chunked(4)
        val row = LayoutElementBuilders.Row.Builder()
            .setWidth(DimensionBuilders.expand())
            .setHeight(DimensionBuilders.expand())
        columns.forEach { column ->
            val col = LayoutElementBuilders.Column.Builder()
                .setWidth(DimensionBuilders.expand())
            column.forEach { option ->
                col.addContent(
                    LayoutElementBuilders.Box.Builder()
                        .setWidth(DimensionBuilders.expand())
                        .setHeight(DimensionBuilders.dp(36f))
                        .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                        .setVerticalAlignment(LayoutElementBuilders.VERTICAL_ALIGN_CENTER)
                        .setModifiers(
                            ModifiersBuilders.Modifiers.Builder()
                                .setClickable(
                                    ModifiersBuilders.Clickable.Builder()
                                        .setId(option.label)
                                        .setOnClick(launchFor(option.minutes))
                                        .build(),
                                )
                                .build(),
                        )
                        .addContent(
                            LayoutElementBuilders.Text.Builder()
                                .setText(option.label)
                                .setFontStyle(
                                    LayoutElementBuilders.FontStyle.Builder()
                                        .setSize(DimensionBuilders.sp(16f))
                                        .setColor(ColorBuilders.argb(0xFFFFFFFF.toInt()))
                                        .build(),
                                )
                                .build(),
                        )
                        .build(),
                )
            }
            row.addContent(col.build())
        }
        return row.build()
    }

    private fun launchFor(minutes: Int): ActionBuilders.Action =
        ActionBuilders.LaunchAction.Builder()
            .setAndroidActivity(
                ActionBuilders.AndroidActivity.Builder()
                    .setPackageName(packageName)
                    .setClassName(KeepAwakeActivity::class.java.name)
                    .addKeyToExtraMapping(
                        KeepAwakeActivity.EXTRA_MINUTES,
                        ActionBuilders.AndroidIntExtra.Builder().setValue(minutes).build(),
                    )
                    .build(),
            )
            .build()
}
