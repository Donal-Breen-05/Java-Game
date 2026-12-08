package main;

import enemy.Zombie ;

import java.io.IOException;
import java.util.Random;

public class EnemySet {

    GamePanel gp;
    Random random = new Random();

    public EnemySet(GamePanel gp) {
        this.gp = gp;
    }

    public void setEnemy() throws IOException {

        for (int i = 0; i < 5; i++) {
            gp.enemy[i] = new Zombie(gp);
            placeRandomly(gp.enemy[i]);
        }
    }

    // finds a random walkable tile and places the zombie there
    private void placeRandomly(Zombie zombie) {

        int col, row;

        do {
            col = random.nextInt(gp.maxWorldCol);
            row = random.nextInt(gp.maxWorldRow);
        } while (gp.tileM.tile[gp.tileM.mapTileArray[col][row]].collision);

        zombie.worldx = col * gp.tileSize;
        zombie.worldy = row * gp.tileSize;
    }

    // used for respawns — walkable AND outside the player's current view
    private void placeOffScreen(Zombie zombie) {

        int col, row;
        int worldx, worldy;

        do {
            col = random.nextInt(gp.maxWorldCol);
            row = random.nextInt(gp.maxWorldRow);
            worldx = col * gp.tileSize;
            worldy = row * gp.tileSize;

        } while (gp.tileM.tile[gp.tileM.mapTileArray[col][row]].collision
                || isOnScreen(worldx, worldy));

        zombie.worldx = worldx;
        zombie.worldy = worldy;
    }

    // true if this world position would currently be visible on the player's screen
    private boolean isOnScreen(int worldx, int worldy) {

        int screenX = worldx - gp.player.worldx + gp.player.screenx;
        int screenY = worldy - gp.player.worldy + gp.player.screeny;

        // add one tile of buffer so zombies don't spawn right at the screen edge
        return screenX > -gp.tileSize && screenX < gp.screenWidth + gp.tileSize
                && screenY > -gp.tileSize && screenY < gp.screenHeight + gp.tileSize;
    }
}