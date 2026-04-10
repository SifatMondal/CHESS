package ChessModel;

import java.io.Serializable;

public class Box implements Serializable {
    public final int x;
    public final int y;
//    public final String BOXNAME;

    public Box(int x, int y){
        this.x = x;
        this.y = y;
//        BOXNAME = toString();
    }

//    might later remove this constructor after adding javafx, only toString method will be kept
    public Box(String BOXNAME){
        x = BOXNAME.charAt(0) - 'a';
        y = BOXNAME.charAt(1) - '1';
    }

    @Override
    public String toString(){
        String temp;
        char xC = (char)((int)'a' + x);
        char yC = (char)(y + (int)'1');
        temp = "" + xC+yC;
        return temp;
    }

    @Override
    public boolean equals(Object ob) {
        if (ob == this) return true;
        if (ob == null) return false;
        return this.x == ((Box) ob).x && this.y == ((Box) ob).y;
    }


    //        ob = (Box) ob;
//        return this.x == ob.x && this.y == ob.y;
//    Box(Box other) {
//        this.x = other.x;
//        this.y = other.y;
//        this.BOXNAME = other.BOXNAME;
//    }

}
