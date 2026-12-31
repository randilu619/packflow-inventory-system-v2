package com.wonder.framework.aws.vo;

public class AwsS3ObjectVO {
    /**
     * 对象路径
     */
    private String key;
    /**
     * 对象大小
     */
    private String size;
    /**
     * 存储类别
     */
    private String storageClass;
    /**
     * 最后修改时间
     */
    private String lastModified;
    /**
     * 分页token
     */
    private String pageToken;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getStorageClass() {
        return storageClass;
    }

    public void setStorageClass(String storageClass) {
        this.storageClass = storageClass;
    }

    public String getLastModified() {
        return lastModified;
    }

    public void setLastModified(String lastModified) {
        this.lastModified = lastModified;
    }

    public String getPageToken() {
        return pageToken;
    }

    public void setPageToken(String pageToken) {
        this.pageToken = pageToken;
    }
}
