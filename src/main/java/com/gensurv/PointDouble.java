package com.gensurv;

public class PointDouble {
   public double x;
   public double y;
   public PointDouble(double x,double y){
    this.x = x;
    this.y = y;
   }
   @Override
   public String toString() {
       return "[x="+String.valueOf(this.x)+" ,y="+String.valueOf(this.y)+" ]";
   }
}
