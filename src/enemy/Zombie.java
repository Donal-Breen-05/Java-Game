package enemy;

import entity.Entity;
import main.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Currency;
import java.util.Objects;
import java.util.Random;

public class Zombie extends Entity{

    public int screenx ;
    public int screeny;

    public String name;

    //zombie states
    public int idelState = 0 ;
    public int followState = 1;
    public int currentState = idelState;

    //is the zombie dead?
    public boolean dead = false;//ironic

    public int actionLockCounter;

    public Zombie (GamePanel gp) throws IOException {
        super(gp);

        //enemy states

        //stats
        this.name = "zombie";
        speed = 2 ;
        maxHealth = 8;
        health = maxHealth;
        damage = 1;

        //for collisions
        solidArea.x = 8 ;
        solidArea.y = 16;
        solidArea.width = 32;
        solidArea.height = 32;

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        //sprite
        direction = "down";
        getImage();
    }

    public void getImage() throws IOException {


        //regular images
        PlayerUp1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/zom-up1.png")));
        PlayerUp2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/zom-up2.png")));
        PlayerDown1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/zom-down1.png")));
        PlayerDown2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/zom-down2.png")));
        PlayerLeft1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/zom-left1.png")));
        PlayerLeft2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream( "/enemy/Zombie/zom-left2.png")));
        PlayerRight1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/zom-right1.png")));
        PlayerRight2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/zom-right2.png")));

        //hurt zombie
        hurtPlayerUp1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/hurt-zom-up1.png")));
        hurtPlayerUp2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/hurt-zom-up2.png")));
        hurtPlayerDown1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/hurt-zom-down1.png")));
        hurtPlayerDown2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/hurt-zom-down2.png")));
        hurtPlayerLeft1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/hurt-zom-left1.png")));
        hurtPlayerLeft2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream( "/enemy/Zombie/hurt-zom-left2.png")));
        hurtPlayerRight1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/hurt-zom-right1.png")));
        hurtPlayerRight2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/enemy/Zombie/hurt-zom-right2.png")));

    }

    public void idleRandomMovement() {


        //check collision
        collisionOn = false;
        gp.cChecker.checkTile(this);

        if (!collisionOn) {
            switch (direction) {
                case "up":
                    worldy -= speed;
                    break;
                case "down":
                    worldy += speed;
                    break;
                case "left":
                    worldx -= speed;
                    break;
                case "right":
                    worldx += speed;
                    break;
            }
        }

        actionLockCounter++;

        if (actionLockCounter >= 240) {

            Random random = new Random();
            int i = random.nextInt(100) + 1;

            if (i <= 25) {
                direction = "up";
            }
            else if (i <= 50) {
                direction = "down";
            }
            else if (i <= 75) {
                direction = "left";
            }
            else {
                direction = "right";
            }

            actionLockCounter = 0;
        }
    }

    public void follow() {

        collisionOn = false;

        int dx = gp.player.worldx - worldx;
        int dy = gp.player.worldy - worldy;

        // pick whichever axis has the larger distance to decide movement direction
        if (Math.abs(dx) > Math.abs(dy)) {
            direction = (dx > 0) ? "right" : "left";
        } else {
            direction = (dy > 0) ? "down" : "up";
        }

        gp.cChecker.checkTile(this);

        if (!collisionOn) {
            switch (direction) {
                case "up":    worldy -= speed; break;
                case "down":  worldy += speed; break;
                case "left":  worldx -= speed; break;
                case "right": worldx += speed; break;
            }
        }
    }

    @Override
    public void takeDamage(int damage) {
        health -= damage;
    }

    public void update(){

        if (knockBack) {
            applyKnockBack();
            return;
        }

        // check radius regardless of current state
        if (currentState == idelState && checkRadius(gp.player, gp.player.detectionRadius)) {
            currentState = followState;
            System.out.println("follow player");
        }

        if (currentState == idelState) {
            idleRandomMovement();
        } else if (currentState == followState) {
            follow();
        }

        // check for death
        if (health <= 0) {
            dead = true;
            return;
        }

        //change sprite image every 10 frames
        spriteCounter++ ;
        if(spriteCounter > 10 ) {
            if (spriteNum ==1) {
                spriteNum = 2;
            } else if (spriteNum == 2 ) {
                spriteNum = 1 ;
            }
            spriteCounter = 0 ;
        }
    }

    public void draw(Graphics2D g2 ,GamePanel gp) {

        // camera-relative position
        screenx = worldx - gp.player.worldx + gp.player.screenx;
        screeny = worldy - gp.player.worldy + gp.player.screeny;

        //improved switch for enemy movement
        BufferedImage image = switch (direction) {
            case "up" -> (spriteNum == 1) ? PlayerUp1 : PlayerUp2;
            case "down" -> (spriteNum == 1) ? PlayerDown1 : PlayerDown2;
            case "left" -> (spriteNum == 1) ? PlayerLeft1 : PlayerLeft2;
            case "right" -> (spriteNum == 1) ? PlayerRight1 : PlayerRight2;
            default -> null;
        };

        //don't draw enemy's not on screen
        if (worldx + gp.tileSize > gp.player.worldx - gp.player.screenx &&
                worldx - gp.tileSize < gp.player.worldx + gp.player.screenx &&
                worldy + gp.tileSize > gp.player.worldy - gp.player.screeny &&
                worldy - gp.tileSize < gp.player.worldy + gp.player.screeny) {

            g2.drawImage(image, screenx, screeny, gp.tileSize, gp.tileSize, null);
        }
    }
}
