package net.eeebsiekat.dungeonry.bounty;

public record Bounty(String id, String name, String description, Goal goal,
                     int minLevel, int maxLevel, int minXp, int maxXp,
                     int timeLimitMinutes, int cooldownMinutes,
                     Boolean shareWithParty, BadgeReward badge, Boolean adventure) {
    public record Goal(String type, String target, int count) { }

    public record BadgeReward(String icon, String color, String title) { }

    public boolean shared() {
        return shareWithParty == null || shareWithParty;
    }

    public boolean worksInAdventure() {
        return adventure != null ? adventure : !goal.type().equals("break_block");
    }
}