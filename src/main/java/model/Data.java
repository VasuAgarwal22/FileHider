package model;

public class Data {
    private int id;
    private String fileName;
    private String path;
    private String email;

    public Data(String email, String fileName, int id, String path) {
        this.fileName = fileName;
        this.id = id;
        this.path = path;
    }

    public Data(String fileName, String path, String email) {
        this.fileName = fileName;
        this.path = path;
        this.email = email;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public Data(String fileName, int id, String path) {
        this.fileName = fileName;
        this.id = id;
        this.path = path;
    }
}
