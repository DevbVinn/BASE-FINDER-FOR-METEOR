package com.example.basefinder;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.ChunkDataEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.render.RenderUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.entity.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;

import java.util.HashMap;
import java.util.Map;

public class BaseFinder extends Module {
    private final SettingGroup sg = settings.getDefaultGroup();

    private final Setting<Integer> maxY = sg.add(new IntSetting.Builder()
        .name("max-y").description("Sadece bu yüksekliğin altı sayılır.")
        .defaultValue(40).range(-64, 320).sliderRange(-64, 100).build());

    private final Setting<Integer> minCount = sg.add(new IntSetting.Builder()
        .name("min-count").description("Bir chunk'ta en az kaç blok olmalı.")
        .defaultValue(5).min(1).sliderMax(30).build());

    private final Setting<Boolean> tracers = sg.add(new BoolSetting.Builder()
        .name("tracers").description("Bulunan yerlere çizgi çek.")
        .defaultValue(true).build());

    private final Setting<SettingColor> color = sg.add(new ColorSetting.Builder()
        .name("color").description("Kutu ve çizgi rengi.")
        .defaultValue(new SettingColor(255, 170, 0, 120)).build());

    // Bulunan chunk -> oradaki ilk bloğun konumu
    private final Map<ChunkPos, BlockPos> found = new HashMap<>();
    private World lastWorld;

    public BaseFinder() {
        super(BaseFinderAddon.CATEGORY, "base-finder", "Yer altındaki olası base'leri işaretler.");
    }

    @Override
    public void onActivate() {
        found.clear();
        if (mc.world == null) return;
        lastWorld = mc.world;
        // Modül açıldığında zaten yüklü olan chunk'ları tara
        for (Chunk chunk : Utils.chunks()) {
            if (chunk instanceof WorldChunk worldChunk) scan(worldChunk);
        }
    }

    // Boyut veya sunucu değişince eski sonuçları sil
    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.world != lastWorld) {
            found.clear();
            lastWorld = mc.world;
        }
    }

    // Sunucudan yeni chunk geldiğinde çalışır
    @EventHandler
    private void onChunkData(ChunkDataEvent event) {
        mc.execute(() -> scan(event.chunk()));
    }

    private void scan(WorldChunk chunk) {
        int count = 0;
        BlockPos first = null;

        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (be.getPos().getY() > maxY.get() || !isBaseBlock(be)) continue;
            count++;
            if (first == null) first = be.getPos();
        }

        if (count >= minCount.get() && found.put(chunk.getPos(), first) == null) {
            info("Olası base: %d, %d, %d (%d blok)", first.getX(), first.getY(), first.getZ(), count);
        }
    }

    private boolean isBaseBlock(BlockEntity be) {
        return be instanceof ChestBlockEntity
            || be instanceof BarrelBlockEntity
            || be instanceof ShulkerBoxBlockEntity
            || be instanceof EnderChestBlockEntity
            || be instanceof AbstractFurnaceBlockEntity
            || be instanceof HopperBlockEntity
            || be instanceof BeaconBlockEntity;
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        for (BlockPos p : found.values()) {
            event.renderer.box(p, color.get(), color.get(), ShapeMode.Both, 0);
            if (tracers.get()) {
                event.renderer.line(RenderUtils.center.x, RenderUtils.center.y, RenderUtils.center.z,
                    p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, color.get());
            }
        }
    }
}
