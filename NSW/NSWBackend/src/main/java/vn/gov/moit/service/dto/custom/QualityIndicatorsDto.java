package vn.gov.moit.service.dto.custom;

public class QualityIndicatorsDto {
    private Integer stt;
    private String name;
    private String unit;
    private String declaredValue;

    public QualityIndicatorsDto() {
    }

    public QualityIndicatorsDto(Integer stt, String name, String unit, String declaredValue) {
        this.stt = stt;
        this.name = name;
        this.unit = unit;
        this.declaredValue = declaredValue;
    }

    public Integer getStt() {
        return stt;
    }

    public void setStt(Integer stt) {
        this.stt = stt;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getDeclaredValue() {
        return declaredValue;
    }

    public void setDeclaredValue(String declaredValue) {
        this.declaredValue = declaredValue;
    }
}
