package com.mushokucraft.client.render;

import com.mushokucraft.staff.StaffItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class StaffItemRenderer extends GeoItemRenderer<StaffItem> {
    public StaffItemRenderer(String modelName) {
        super(new StaffItemModel(modelName));
    }
}
