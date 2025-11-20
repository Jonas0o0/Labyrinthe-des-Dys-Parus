package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.domain.maze.CoopMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.utils.Request;

public class Player {
    private String nickname;
    private int y;
    private int x;
    private int score;

    public Player(String nickname) {
        this.nickname = nickname;
        this.x = 1;
        this.y = 1;
        this.score = 0;
    }

    public String getNickname() {return nickname;}

    public void setNickname(String nickname) {this.nickname = nickname;}

    public int getY() {return y;}

    public void setY(int y) {this.y = y;}

    public int getX() {return x;}

    public void setX(int x) {this.x = x;}


    public int getScore() {return score;}
    public void setScore(int score) {this.score = score;}

    public void markCell(Maze current){
        for(int row = -1; row<=1; row++){
            for(int col = -1; col<=1; col++){
                current.mark(x+row,y+col);
            }
        }
    }

    public boolean move(Direction direction, Maze maze){
        if (maze.isCompleted()){
            return false;
        }

        int newY = this.y + direction.getDir()[1];
        int newX = this.x + direction.getDir()[0];

        if (newY < 0 || newY >= maze.getHeight() || newX < 0 || newX >= maze.getWidth()){
            return false;
        }
        if (maze.isWall(newY, newX)){
            return false;
        }

        this.y = newY;
        this.x = newX;
        this.score++;

        int[] end = maze.getEnd();
        if(end != null && this.y == end[0] && this.x == end[1]){
            maze.setMazecomplet(true);
            if (maze.getDifficulty() != null) {
                this.score += (int) (maze.getDifficulty().getDif() - 20);
            }
        }
        if (maze.getCell(this.y, this.x) == Cell.Lever) {
            CoopMaze coopMaze = (CoopMaze)maze;
            coopMaze.activateLever(this.y, this.x);
        }
        return true;
    }
}
