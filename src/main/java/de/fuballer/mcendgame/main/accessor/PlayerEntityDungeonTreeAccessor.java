package de.fuballer.mcendgame.main.accessor;

import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree;

public interface PlayerEntityDungeonTreeAccessor {
    PlayerDungeonTree mcendgame$getDungeonTree();

    void mcendgame$setDungeonTree(PlayerDungeonTree dungeonTree);
}