package MINIPROJECT2;

import java.util.*;

public class MiniProject2{

    static void displayboard(int r,int c,ArrayList<int[]> snake,int rowfood,int colfood,int[] exit){
        System.out.println("===================================");
        System.out.println("\n            GROWING SNAKE");
        System.out.println("===================================");

        for(int i=0;i<r;i++){
            for(int j=0;j<c;j++){

                if((i==0||i==r-1)&&(j==0||j==c-1)){
                    System.out.print("🏁");
                }
                else if(exit!=null&&i==exit[0]&&j==exit[1]){
                    System.out.print("🚪");
                }
                else if(i==0||i==r-1||j==0||j==c-1){
                    System.out.print("⬛");
                }
                else if(i==snake.get(0)[0] && j==snake.get(0)[1]){
                    System.out.print("🐍");
                }
                else if(rowfood==i&&colfood==j){
                    System.out.print("🐀");
                }
                else{
                    boolean body=false;

                    for(int k=1;k<snake.size();k++){
                        if(snake.get(k)[0]==i&&snake.get(k)[1]==j){
                            body=true;
                            break;
                        }
                    }

                    if(body){
                        System.out.print("🔴");
                    }
                    else{
                        System.out.print("⬜");
                    }
                }
            }
            System.out.println();
        }
    }

    static void displaystatus(int score,int collected,int remaining,int length,int moves){

        System.out.println("Score                 :"+score);
        System.out.println("FoodsCollected        :"+collected);
        System.out.println("FoodsRemaining        :"+remaining);
        System.out.println("Snake Length          :"+length);
        System.out.println("Moves                 :"+moves);
    }

    static int generateposition(int size){
        return 1+(int)(Math.random()*(size-2));
    }

    static int[] generatefood(int r,int c,ArrayList<int[]> snake){

        ArrayList<int[]> empty=new ArrayList<>();

        for(int i=1;i<r-1;i++){
            for(int j=1;j<c-1;j++){

                boolean occupied=false;

                for(int[] part:snake){
                    if(part[0]==i&&part[1]==j){
                        occupied=true;
                        break;
                    }
                }

                if(!occupied){
                    empty.add(new int[]{i,j});
                }
            }
        }

        if(empty.size()==0){
            return null;
        }

        return empty.get((int)(Math.random()*empty.size()));
    }

    static int[] generateexit(int r,int c){
        int side=(int)(Math.random()*4);
        if(side==0){
            return new int[]{0,generateposition(c)};
        }
        else if(side==1){
            return new int[]{r-1,generateposition(c)};
        }
        else if(side==2){
            return new int[]{generateposition(r),0};
        }
        else{
            return new int[]{generateposition(r),c-1};
        }
    }

    static int checkcollision(ArrayList<int[]> snake,int row,int col){

        for(int i=1;i<snake.size();i++){
            if(snake.get(i)[0]==row && snake.get(i)[1]==col){
                return i;
            }
        }

        return -1;
    }

    public static void main(String[] args){

        Scanner sc=new Scanner(System.in);

        System.out.print("Enter the row size:");
        int r=sc.nextInt();

        System.out.print("Enter the column size:");
        int c=sc.nextInt();

        System.out.print("Enter the number of power foods to collect:");
        int f=sc.nextInt();

        if(r<5||c<5||f<1){
            System.out.println("Invalid input!");
            sc.close();
            return;
        }

        int score=0;
        int collected=0;
        int remaining=f;
        int length=1;
        int moves=0;

        ArrayList<int[]> snake=new ArrayList<>();

        int snakerow=generateposition(r);
        int snakecol=generateposition(c);

        snake.add(new int[]{snakerow,snakecol});

        int[] food=generatefood(r,c,snake);

        int rowfood=food[0];
        int colfood=food[1];

        int[] exit=null;

        boolean gameover=false;
        boolean win=false;

        while(!gameover){

            displaystatus(score,collected,remaining,length,moves);
            displayboard(r,c,snake,rowfood,colfood,exit);

            System.out.print("Enter direction (U/D/L/R):");
            char move=sc.next().toUpperCase().charAt(0);

            int newrow=snake.get(0)[0];
            int newcol=snake.get(0)[1];

            if(move=='U'){
                newrow--;
            }
            else if(move=='D'){
                newrow++;
            }
            else if(move=='L'){
                newcol--;
            }
            else if(move=='R'){
                newcol++;
            }
            else{
                System.out.println("Invalid direction!");
                continue;
            }
            moves++;
            if(newrow==0||newrow==r-1||newcol==0||newcol==c-1){
                if(exit!=null && newrow==exit[0] && newcol==exit[1]){
                    win=true;
                    gameover=true;
                    break;
                }
                if(newrow==0){
                    newrow=r-2;
                }
                else if(newrow==r-1){
                    newrow=1;
                }

                if(newcol==0){
                    newcol=c-2;
                }
                else if(newcol==c-1){
                    newcol=1;
                }
            }

            boolean eating=remaining>0 && newrow==rowfood && newcol==colfood;

            boolean collision=false;
            int meeting=-1;

            for(int i=1;i<snake.size();i++){
                if(newrow==snake.get(i)[0]&&newcol==snake.get(i)[1]){
                    collision=true;
                    meeting=i;
                    break;
                }
            }
            if(snake.size()==1 && newrow==snake.get(0)[0]&&newcol==snake.get(0)[1]){
                length=0;
                gameover=true;
                break;
            }

            if(meeting!=-1){

                while(snake.size()>meeting){
                    snake.remove(snake.size()-1);
                }

                snake.set(0,new int[]{newrow,newcol});
            }
            else{
                snake.add(0,new int[]{newrow,newcol});

                if(!eating){
                    snake.remove(snake.size()-1);
                }
            }

            length=snake.size();

            if(eating){

                score+=10;
                collected++;
                remaining--;

                if(remaining==0){
                    exit=generateexit(r,c);
                    rowfood=-1;
                    colfood=-1;
                }
                else{
                    food=generatefood(r,c,snake);

                    if(food==null){
                        gameover=true;
                    }
                    else{
                        rowfood=food[0];
                        colfood=food[1];
                    }
                }
            }
        }
        displaystatus(score,collected,remaining,length,moves);
        displayboard(r,c,snake,rowfood,colfood,exit);
        if(win){
            System.out.println("Congratulations! You Win!");
        }else{
            System.out.println("Game Over!");
        }
        sc.close();
    }
}
