package fr.univlille.iut.s302.dysparus.domain;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class Player {
    private String nickname;
    private int y;
    private int x;
    private Maze currentMaze;
    private int score;

    public Player(String nickname) {
        this.nickname = nickname;
        this.x = 1;
        this.y = 1;
        this.score = 0;
    }

    public void setCurrentMaze(Maze newCurrentMazer){this.currentMaze=newCurrentMazer;}

    public String getNickname() {return nickname;}

    public void setNickname(String nickname) {this.nickname = nickname;}

    public int getY() {return y;}

    public void setY(int y) {this.y = y;}

    public int getX() {return x;}

    public void setX(int x) {this.x = x;}

    public Maze getCurrentMaze() {return this.currentMaze;}

    public int getScore() {return score;}
    public void setScore(int score) {this.score = score;}

    public void marckCell(){
        for (int row = -1 ; row <= 1; row++) {
            for (int col = -1 ; col <= 1; col++) {
                this.getCurrentMaze().getCell(row+getX(), col+getY()).setMarked(true);
            }
        }
    }

}
