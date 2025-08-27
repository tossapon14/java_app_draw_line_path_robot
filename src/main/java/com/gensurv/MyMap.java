package com.gensurv;

public class MyMap {
    private String[] data;
    private static String[] index = { "window", "name", "mapPath", "origin_x", "origin_y", "file" };
    private int size;

    public MyMap(int length) {
        data = new String[length];
    }

    public MyMap(String data) {
        this.data = data.split(",");
        size = this.data.length;
    }

    public void add(String key, String value) {
        int search = -1;
        for (int i = 0; i < 6; i++) {
            if (index[i] == key) {
                search = i;
            }
        }
        try {
            data[search] = value;
        } catch (Exception error) {
            error.printStackTrace();
        }
    }

    public <T> T get(String key) {

        try {
            String _data = null;
            switch (key) {
                case "window":
                    _data = data[0];
                    break;
                case "name":
                    _data = data[1];
                    break;
                case "mapPath":
                    _data = data[2];
                    break;
                case "origin_x":
                    _data = data[3];
                    break;
                case "origin_y":
                    _data = data[4];
                    break;
                case "file":
                    if (data.length <= 5) {
                        return null;
                    } else {
                        String[] arraydata = new String[this.size - 5];
                        for (int i = 5, j = 0; i < size; i++, j++) {
                            arraydata[j] = data[i];
                        }
                        return (T) arraydata;
                    }

                default:
                    break;
            }
            return (T) _data;
        } catch (Exception error) {
            return null;
        }
    }

    public String getToString() {
        String result = "";
       for(int i=0;i<this.data.length;i++){
            result += data[i] + ",";
        }
        return result;
    }

}
