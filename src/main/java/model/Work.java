package model;

import java.math.BigDecimal;

public class Work {
    private int workId;
    private int authorId;
    private String name;
    private String technique;
    private BigDecimal length;
    private BigDecimal width;
    private BigDecimal height;
    private int safeCost;

    public Work(int workId, int authorId, String name, String technique,
                BigDecimal length, BigDecimal width, BigDecimal height, int safeCost) {
        this.workId = workId;
        this.authorId = authorId;
        this.name = name;
        this.technique = technique;
        this.length = length;
        this.width = width;
        this.height = height;
        this.safeCost = safeCost;
    }

    // Геттеры и сеттеры
    public int getWorkId() { return workId; }
    public void setWorkId(int workId) { this.workId = workId; }
    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTechnique() { return technique; }
    public void setTechnique(String technique) { this.technique = technique; }
    public BigDecimal getLength() { return length; }
    public void setLength(BigDecimal length) { this.length = length; }
    public BigDecimal getWidth() { return width; }
    public void setWidth(BigDecimal width) { this.width = width; }
    public BigDecimal getHeight() { return height; }
    public void setHeight(BigDecimal height) { this.height = height; }
    public int getSafeCost() { return safeCost; }
    public void setSafeCost(int safeCost) { this.safeCost = safeCost; }

    @Override
    public String toString() {
        return "Work{id=" + workId + ", name='" + name + "', safeCost=" + safeCost + "}";
    }
}