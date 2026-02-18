package com.piabor.azqr;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.piabor.azqr.SchemaModel.FieldDef;
import com.piabor.azqr.SchemaModel.Spec;
import com.piabor.azqr.SchemaModel.TypeDef;
import com.squareup.javapoet.AnnotationSpec;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.FieldSpec;
import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import javax.lang.model.element.Modifier;

public final class SpecGenerator {

  public static void main(String[] args) throws Exception {
    if (args.length < 3) {
      throw new IllegalArgumentException("Usage: <specYamlPath> <outputDir> <basePackage>");
    }
    String specPath = args[0];
    String outDir = args[1];
    String basePackage = args[2];

    ObjectMapper om = new ObjectMapper(new YAMLFactory());
    Spec spec = om.readValue(new File(specPath), Spec.class);

    String genPkg = basePackage + "." + spec.generatedPackageSuffix;

    Path out = Path.of(outDir);
    Files.createDirectories(out);

    // Generate all types
    for (Map.Entry<String, TypeDef> e : spec.types.entrySet()) {
      String typeName = e.getKey();
      TypeDef typeDef = e.getValue();
      generateType(genPkg, typeName, typeDef, out);
    }
  }

  @SuppressWarnings("MethodLength")
  private static void generateType(String genPkg, String typeName, TypeDef typeDef, Path out)
      throws Exception {
    TypeSpec.Builder b = TypeSpec.classBuilder(typeName)
        .addModifiers(Modifier.PUBLIC);

    // default ctor
    b.addMethod(MethodSpec.constructorBuilder().addModifiers(Modifier.PUBLIC).build());

    for (FieldDef f : typeDef.fields) {
      TypeName fieldType = resolveType(genPkg, f.type);

      FieldSpec.Builder fb = FieldSpec.builder(fieldType, f.name, Modifier.PRIVATE);

      // @TlvField(...)
      ClassName tlvField = ClassName.get("com.piabor.azqr.tlv", "TlvField");
      ClassName tlvType = ClassName.get("com.piabor.azqr.tlv", "TlvType");

      AnnotationSpec.Builder annBuilder = AnnotationSpec.builder(tlvField)
          .addMember("id", "$S", f.id)
          .addMember("format", "$S", f.format == null ? "-" : f.format)
          .addMember("minLen", "$L", f.minLen)
          .addMember("maxLen", "$L", f.maxLen)
          .addMember("required", "$L", f.required)
          .addMember("status", "$S", f.status == null ? "O" : f.status)
          .addMember("type", "$T.$L", tlvType, f.tlvType == null ? "PRIMITIVE" : f.tlvType);

      // Add order if specified
      if (f.order >= 0) {
        annBuilder.addMember("order", "$L", f.order);
      }

      AnnotationSpec ann = annBuilder.build();

      fb.addAnnotation(ann);
      b.addField(fb.build());

      // getter
      String getter = "get" + upper1(f.name);
      b.addMethod(MethodSpec.methodBuilder(getter)
          .addModifiers(Modifier.PUBLIC)
          .returns(fieldType)
          .addStatement("return this.$N", f.name)
          .build());

      // setter
      String setter = "set" + upper1(f.name);
      b.addMethod(MethodSpec.methodBuilder(setter)
          .addModifiers(Modifier.PUBLIC)
          .addParameter(fieldType, f.name)
          .addStatement("this.$N = $N", f.name, f.name)
          .build());
    }

    JavaFile javaFile = JavaFile.builder(genPkg, b.build())
        .skipJavaLangImports(true)
        .build();

    javaFile.writeTo(out);
  }

  private static TypeName resolveType(String genPkg, String t) {
    if (t == null) {
      return ClassName.get(String.class);
    }

    switch (t) {
      case "String":
        return ClassName.get(String.class);
      case "Integer":
        return ClassName.get(Integer.class);
      default:
        // fully qualified?
        if (t.contains(".")) {
          int last = t.lastIndexOf('.');
          return ClassName.get(t.substring(0, last), t.substring(last + 1));
        }
        // generated type
        return ClassName.get(genPkg, t);
    }
  }

  private static String upper1(String s) {
    if (s == null || s.isEmpty()) {
      return s;
    }
    return Character.toUpperCase(s.charAt(0)) + s.substring(1);
  }

}
