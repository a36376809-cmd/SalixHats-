package dev.salix.hats;

import org.bukkit.Material;

import java.util.List;

public record HatDefinition(
        String id,
        String nameMiniMessage,
        Material material,
        String itemModel,
        List<String> loreMiniMessage
) {}
