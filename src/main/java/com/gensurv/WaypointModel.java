package com.gensurv;

import java.util.ArrayList;

public class WaypointModel {
    private PointDouble[] waypoint = new PointDouble[0];
    private ArrayList<String[]> data =new ArrayList<String[]>(0);
    public int modeAction = 1; // 0 => hide   1 => default show 2 => focus
    private String key;
    private String name;
    private String fullPath;
    public String firstPointLabel = "";
    public String lastPointLabel = "";

    public WaypointModel(String key,String name,String fullPath,PointDouble[] waypoint,ArrayList<String[]> data,String firstPointLabel, String lastPointLabel){
        this.key = key;
        this.name =name;
        this.fullPath = fullPath;
        this.waypoint = waypoint;
        this.data =data;
        this.firstPointLabel=firstPointLabel;
        this.lastPointLabel=lastPointLabel;
    };

    public WaypointModel(PointDouble[] waypoint,ArrayList<String[]> data){
        this.waypoint = waypoint;
        this.data =data;
    }
    public String getKey(){return this.key;}
    public String getFullPath(){return this.fullPath;}
    public String getName(){return this.name;}
    public ArrayList<String[]> getData(){return this.data;}
    public PointDouble[] getWaypoint(){return this.waypoint;}
    public void setWaypoint(PointDouble[] waypoint){
          this.waypoint = waypoint;
    }
}

