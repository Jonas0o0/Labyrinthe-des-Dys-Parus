package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.domain.maze.CoopMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.utils.Request;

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
        int[] orientation = new int[]{
                this.x + direction.getDir()[0],
                this.y + direction.getDir()[1]
        };

        int[] end = maze.getEnd();
        if (orientation[0] < 0 || orientation[1] < 0 || orientation[0] > maze.getWidth()-1 || orientation[1] > maze.getHeight()-1){
            return false;
        }
        if (maze.isWall(orientation[0], orientation[1])){
            return false;
        }
        if (maze.isCompleted()){
            return false;
        }
        this.x = orientation[0];
        this.y = orientation[1];
        this.score++;
        if(orientation[0] == end[0] && orientation[1] == end[1]){
            maze.setMazecomplet(true);
            this.score += (int) (maze.getDifficulty().getDif() - 20);
            return true;
        }
        if (maze.getCell(this.x, this.y) == Cell.Lever) {
            CoopMaze coopMaze = (CoopMaze)maze;
            coopMaze.activateLever(this.x, this.y);
        }
        return false;
    }
}
