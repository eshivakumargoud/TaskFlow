package dev.portfolio;
public class JobLogic {
 public static long execute(String kind,int value){if(value<0||value>1000000)throw new IllegalArgumentException("value out of range");return switch(kind){case "SUM" -> (long)value*(value+1)/2;case "SQUARE" -> (long)value*value;default -> throw new IllegalArgumentException("unknown kind");};}
 public static String failureState(int attempts){return attempts>=3?"FAILED":"QUEUED";}
}
