package net.eeebsiekat.dungeonry.dungeon;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.RandomSource;

final class MobGroups {
    // Repeat a mob to make it more common
    private static final List<List<String>> LAND = List.of(
            List.of("zombie", "zombie", "skeleton"),
            List.of("spider", "cave_spider", "silverfish"),
            List.of("husk", "husk", "stray"),
            List.of("vindicator", "pillager", "pillager"));

    private static final List<String> WATER = List.of("drowned", "drowned", "drowned", "bogged");

    static CompoundTag config(boolean sewer, int tier, RandomSource random) {
        List<String> mobs = sewer ? WATER : LAND.get(random.nextInt(LAND.size()));

        CompoundTag config = new CompoundTag();
        config.putFloat("simultaneous_mobs", tier + 1);
        config.putFloat("simultaneous_mobs_added_per_player", tier == 3 ? 1.0F : 0.5F);
        config.putFloat("total_mobs", tier == 1 ? 4 : tier == 2 ? 6 : 10);
        config.putFloat("total_mobs_added_per_player", tier == 3 ? 3 : 2);
        config.putInt("ticks_between_spawn", tier == 1 ? 30 : 20);

        CompoundTag reward = new CompoundTag();
        reward.putString("data", "dungeonry:spawners/tier" + tier);
        reward.putInt("weight", 1);

        ListTag rewards = new ListTag();
        rewards.add(reward);
        config.put("loot_tables_to_eject", rewards);

        ListTag potentials = new ListTag();

        for (String mob : mobs) {
            CompoundTag entity = new CompoundTag();
            entity.putString("id", "minecraft:" + mob);

            CompoundTag data = new CompoundTag();
            data.put("entity", entity);

            if (tier > 1) {
                CompoundTag equipment = new CompoundTag();
                equipment.putString("loot_table", "minecraft:equipment/trial_chamber");
                equipment.putFloat("slot_drop_chances", 0.0F);
                data.put("equipment", equipment);
            }

            CompoundTag potential = new CompoundTag();
            potential.putInt("weight", 1);
            potential.put("data", data);
            potentials.add(potential);
        }

        config.put("spawn_potentials", potentials);
        return config;
    }
}