package com.piabor.azqr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

public final class SchemaModel {

  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Spec {
    public String generatedPackageSuffix;
    public String rootClass;
    public Map<String, TypeDef> types;
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class TypeDef {
    public List<FieldDef> fields;
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class FieldDef {
    public String id;
    public String name;
    public String type;     // String, Integer, fully-qualified, or another generated type name
    public String format;   // n/an/ans/u/-
    public int minLen;
    public int maxLen;
    public boolean required;
    public String status;   // M/C/O
    public String tlvType;  // PRIMITIVE/TEMPLATE/CRC
    public int order = -1;  // Encoding order, -1 means unspecified (use tag ID order)
  }

}
