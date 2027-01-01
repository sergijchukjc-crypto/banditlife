package com.banditlife.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class PlayerData {
    private String currentClass = "BANDIT";
    private int wantedLevel = 0;
    private int arrests = 0;
    private boolean initialized = false;

    private BlockPos lairPos = BlockPos.ZERO;
    private BlockPos campPos = BlockPos.ZERO;

    private long skillCooldownEnd = 0L;
    private long shadowStepEnd = 0L;
    private long summonCooldownEnd = 0L;

    private final Map<String, Integer> classRanks = new HashMap<>();
    private final Map<String, Integer> classXp = new HashMap<>();
    private final Map<String, Integer> classCoins = new HashMap<>();
    private final Map<String, ListTag> savedInventories = new HashMap<>();

    private final SimpleContainer ancestralStash = new SimpleContainer(8);

    public PlayerData() {
        String[] classes = {"BANDIT", "HUNTER", "ASSASSIN", "PICKPOCKET", "PHOENIX"};
        for (String c : classes) {
            classRanks.put(c, 1);
            classXp.put(c, 0);
            classCoins.put(c, c.equals("BANDIT") ? 150 : 50);
        }
    }

    public String getCurrentClass() { return currentClass; }
    public void setCurrentClass(String currentClass) { this.currentClass = currentClass; }

    public int getWantedLevel() { return wantedLevel; }
    public void setWantedLevel(int wantedLevel) { this.wantedLevel = Math.max(0, Math.min(5, wantedLevel)); }

    public int getArrests() { return arrests; }
    public void setArrests(int arrests) { this.arrests = arrests; }

    public boolean isInitialized() { return initialized; }
    public void setInitialized(boolean initialized) { this.initialized = initialized; }

    public BlockPos getLairPos() { return lairPos; }
    public void setLairPos(BlockPos lairPos) { this.lairPos = lairPos; }

    public BlockPos getCampPos() { return campPos; }
    public void setCampPos(BlockPos campPos) { this.campPos = campPos; }

    public long getSkillCooldownEnd() { return skillCooldownEnd; }
    public void setSkillCooldownEnd(long skillCooldownEnd) { this.skillCooldownEnd = skillCooldownEnd; }

    public long getShadowStepEnd() { return shadowStepEnd; }
    public void setShadowStepEnd(long shadowStepEnd) { this.shadowStepEnd = shadowStepEnd; }

    public long getSummonCooldownEnd() { return summonCooldownEnd; }
    public void setSummonCooldownEnd(long summonCooldownEnd) { this.summonCooldownEnd = summonCooldownEnd; }

    public int getRank(String clazz) { return classRanks.getOrDefault(clazz, 1); }
    public void setRank(String clazz, int rank) { classRanks.put(clazz, Math.max(1, Math.min(5, rank))); }

    public int getXp(String clazz) { return classXp.getOrDefault(clazz, 0); }
    public void setXp(String clazz, int xp) { classXp.put(clazz, Math.max(0, xp)); }

    public int getCoins() { return classCoins.getOrDefault(currentClass, 0); }
    public int getCoins(String clazz) { return classCoins.getOrDefault(clazz, 0); }
    public void setCoins(int amount) { classCoins.put(currentClass, Math.max(0, amount)); }
    public void addCoins(int delta) { setCoins(getCoins() + delta); }

    public SimpleContainer getAncestralStash() { return ancestralStash; }

    public int getUnlockedStashSlots() {
        int maxRankCount = 0;
        for (int rank : classRanks.values()) {
            if (rank >= 5) maxRankCount++;
        }
        return Math.min(8, 3 + maxRankCount);
    }

    public void switchClassWithInventory(Player player, String newClass) {
        if (this.currentClass.equals(newClass)) return;

        ListTag currentInvTag = new ListTag();
        player.getInventory().save(currentInvTag);
        savedInventories.put(this.currentClass, currentInvTag);

        player.getInventory().clearContent();
        this.currentClass = newClass;

        if (savedInventories.containsKey(newClass)) {
            player.getInventory().load(savedInventories.get(newClass));
        }
        player.inventoryMenu.broadcastChanges();
    }

    public void copyFrom(PlayerData source) {
        this.currentClass = source.currentClass;
        this.wantedLevel = source.wantedLevel;
        this.arrests = source.arrests;
        this.initialized = source.initialized;
        this.lairPos = source.lairPos;
        this.campPos = source.campPos;
        this.skillCooldownEnd = source.skillCooldownEnd;
        this.shadowStepEnd = source.shadowStepEnd;
        this.summonCooldownEnd = source.summonCooldownEnd;

        this.classRanks.clear();
        this.classRanks.putAll(source.classRanks);
        this.classXp.clear();
        this.classXp.putAll(source.classXp);
        this.classCoins.clear();
        this.classCoins.putAll(source.classCoins);

        this.savedInventories.clear();
        for (Map.Entry<String, ListTag> entry : source.savedInventories.entrySet()) {
            this.savedInventories.put(entry.getKey(), entry.getValue().copy());
        }

        for (int i = 0; i < 8; i++) {
            this.ancestralStash.setItem(i, source.ancestralStash.getItem(i).copy());
        }
    }

    public void saveNBTData(CompoundTag nbt) {
        nbt.putString("CurrentClass", currentClass);
        nbt.putInt("WantedLevel", wantedLevel);
        nbt.putInt("Arrests", arrests);
        nbt.putBoolean("Initialized", initialized);
        nbt.putLong("LairPos", lairPos.asLong());
        nbt.putLong("CampPos", campPos.asLong());
        nbt.putLong("SkillCd", skillCooldownEnd);
        nbt.putLong("ShadowStep", shadowStepEnd);
        nbt.putLong("SummonCd", summonCooldownEnd);

        CompoundTag ranksTag = new CompoundTag();
        classRanks.forEach(ranksTag::putInt);
        nbt.put("ClassRanks", ranksTag);

        CompoundTag xpTag = new CompoundTag();
        classXp.forEach(xpTag::putInt);
        nbt.put("ClassXp", xpTag);

        CompoundTag coinsTag = new CompoundTag();
        classCoins.forEach(coinsTag::putInt);
        nbt.put("ClassCoins", coinsTag);

        CompoundTag invsTag = new CompoundTag();
        savedInventories.forEach(invsTag::put);
        nbt.put("SavedInventories", invsTag);

        ListTag stashList = new ListTag();
        for (int i = 0; i < 8; i++) {
            ItemStack stack = ancestralStash.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putByte("Slot", (byte) i);
                stack.save(itemTag);
                stashList.add(itemTag);
            }
        }
        nbt.put("AncestralStash", stashList);
    }

    public void loadNBTData(CompoundTag nbt) {
        if (nbt.contains("CurrentClass")) currentClass = nbt.getString("CurrentClass");
        wantedLevel = nbt.getInt("WantedLevel");
        arrests = nbt.getInt("Arrests");
        initialized = nbt.getBoolean("Initialized");
        lairPos = BlockPos.of(nbt.getLong("LairPos"));
        campPos = BlockPos.of(nbt.getLong("CampPos"));
        skillCooldownEnd = nbt.getLong("SkillCd");
        shadowStepEnd = nbt.getLong("ShadowStep");
        summonCooldownEnd = nbt.getLong("SummonCd");

        if (nbt.contains("ClassRanks")) {
            CompoundTag ranksTag = nbt.getCompound("ClassRanks");
            for (String key : ranksTag.getAllKeys()) classRanks.put(key, ranksTag.getInt(key));
        }
        if (nbt.contains("ClassXp")) {
            CompoundTag xpTag = nbt.getCompound("ClassXp");
            for (String key : xpTag.getAllKeys()) classXp.put(key, xpTag.getInt(key));
        }
        if (nbt.contains("ClassCoins")) {
            CompoundTag coinsTag = nbt.getCompound("ClassCoins");
            for (String key : coinsTag.getAllKeys()) classCoins.put(key, coinsTag.getInt(key));
        }
        if (nbt.contains("SavedInventories")) {
            CompoundTag invsTag = nbt.getCompound("SavedInventories");
            for (String key : invsTag.getAllKeys()) {
                savedInventories.put(key, invsTag.getList(key, Tag.TAG_COMPOUND));
            }
        }

        ancestralStash.clearContent();
        if (nbt.contains("AncestralStash")) {
            ListTag stashList = nbt.getList("AncestralStash", Tag.TAG_COMPOUND);
            for (int i = 0; i < stashList.size(); i++) {
                CompoundTag itemTag = stashList.getCompound(i);
                int slot = itemTag.getByte("Slot") & 255;
                if (slot < 8) {
                    ancestralStash.setItem(slot, ItemStack.of(itemTag));
                }
            }
        }
    }
}
