package dev.xcwyh.lab.common;

public enum TableColumnEnum {
    /** 删除标识[0：未删除、1：已删除] */
    DEL_FLAG_0(0, "未删除"),
    DEL_FLAG_1(1, "已删除"),
    /** 实验记录表 del_flag 默认值 */
    EXPERIMENT_NOTE_DEL_FLAG_DEFAULT_VALUE(0, "未删除");

    private final int code;
    private final String desc;

    TableColumnEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
