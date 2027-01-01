package com.example.basefinder;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;

// Meteor'un addon'u yüklerken kullandığı giriş noktası
public class BaseFinderAddon extends MeteorAddon {
    public static final Category CATEGORY = new Category("BaseFinder");

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public void onInitialize() {
        Modules.get().add(new BaseFinder());
    }

    @Override
    public String getPackage() {
        return "com.example.basefinder";
    }
}
