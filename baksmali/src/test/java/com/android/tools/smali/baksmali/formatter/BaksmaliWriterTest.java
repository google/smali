/*
 * Copyright 2021, Google LLC
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *     * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *     * Neither the name of Google LLC nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.android.tools.smali.baksmali.formatter;

import com.android.tools.smali.baksmali.BaksmaliOptions;
import com.android.tools.smali.baksmali.BaksmaliTestUtils;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableCallSiteReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodHandleReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodProtoReference;
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableAnnotationEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableArrayEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableCharEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableEnumEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableFieldEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableMethodEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableMethodHandleEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableMethodTypeEncodedValue;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableTypeEncodedValue;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.android.tools.smali.dexlib2.MethodHandleType;
import com.android.tools.smali.dexlib2.iface.reference.MethodHandleReference;
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

public class BaksmaliWriterTest {

    private StringWriter output;

    @Before
    public void setup() {
        output = new StringWriter();
    }

    @Test
    public void testWriteMethodDescriptor_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeMethodDescriptor(getMethodReferenceWithSpaces());

        Assert.assertEquals(
                "Ldefining/class/`with spaces`;->`methodName with spaces`(L`param with spaces 1`;L`param with spaces 2`;)" +
                        "Lreturn/type/`with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteShortMethodDescriptor_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeShortMethodDescriptor(getMethodReferenceWithSpaces());

        Assert.assertEquals(
                "`methodName with spaces`(L`param with spaces 1`;L`param with spaces 2`;)" +
                        "Lreturn/type/`with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteMethodProtoDescriptor_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeMethodProtoDescriptor(getMethodProtoReferenceWithSpaces());

        Assert.assertEquals(
                "(L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteFieldDescriptor_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeFieldDescriptor(getFieldReferenceWithSpaces());

        Assert.assertEquals("Ldefining/class/`with spaces`;->`fieldName with spaces`:Lfield/`type with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteShortFieldDescriptor_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeShortFieldDescriptor(getFieldReferenceWithSpaces());

        Assert.assertEquals("`fieldName with spaces`:Lfield/`type with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteMethodHandle_fieldAccess_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeMethodHandle(getMethodHandleReferenceForFieldWithSpaces());

        Assert.assertEquals("instance-get@Ldefining/class/`with spaces`;->`fieldName with spaces`:" +
                "Lfield/`type with spaces`;", output.toString());
    }

    @Test
    public void testWriteMethodHandle_methodAccess_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeMethodHandle(getMethodHandleReferenceForMethodWithSpaces());

        Assert.assertEquals("invoke-instance@Ldefining/class/`with spaces`;->`methodName with spaces`(" +
                        "L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteCallsite_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeCallSite(new ImmutableCallSiteReference(
                "callsiteName with spaces",
                getInvokeStaticMethodHandleReferenceForMethodWithSpaces(),
                "callSiteMethodName with spaces",
                getMethodProtoReferenceWithSpaces(),
                ImmutableList.of(
                        new ImmutableFieldEncodedValue(getFieldReferenceWithSpaces()),
                        new ImmutableMethodEncodedValue(getMethodReferenceWithSpaces()))));

        Assert.assertEquals(
                "`callsiteName with spaces`(\"callSiteMethodName with spaces\", " +
                        "(L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;, " +
                        "Ldefining/class/`with spaces`;->`fieldName with spaces`:Lfield/`type with spaces`;, " +
                        "Ldefining/class/`with spaces`;->`methodName with spaces`(" +
                        "L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;)@" +
                        "Ldefining/class/`with spaces`;->`methodName with spaces`(" +
                        "L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_annotation_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(new ImmutableAnnotationEncodedValue(
                "Lannotation/type with spaces;",
                ImmutableSet.of(
                        new ImmutableAnnotationElement("element with spaces 1",
                                new ImmutableFieldEncodedValue(getFieldReferenceWithSpaces())),
                        new ImmutableAnnotationElement("element with spaces 2",
                                new ImmutableMethodEncodedValue(getMethodReferenceWithSpaces()))
                )));

        Assert.assertEquals(
                ".subannotation Lannotation/`type with spaces`;" + System.lineSeparator() +
                        "    `element with spaces 1` = Ldefining/class/`with spaces`;->`fieldName with spaces`:Lfield/`type with spaces`;" + System.lineSeparator() +
                        "    `element with spaces 2` = Ldefining/class/`with spaces`;->`methodName with spaces`(" +
                        "L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;" + System.lineSeparator() +
                        ".end subannotation",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_array_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(new ImmutableArrayEncodedValue(ImmutableList.of(
                new ImmutableFieldEncodedValue(getFieldReferenceWithSpaces()),
                new ImmutableMethodEncodedValue(getMethodReferenceWithSpaces()))));

        Assert.assertEquals(
                "{" + System.lineSeparator() +
                        "    Ldefining/class/`with spaces`;->`fieldName with spaces`:Lfield/`type with spaces`;," + System.lineSeparator() +
                        "    Ldefining/class/`with spaces`;->`methodName with spaces`(L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;" + System.lineSeparator() +
                        "}",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_field_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(new ImmutableFieldEncodedValue(getFieldReferenceWithSpaces()));

        Assert.assertEquals(
                "Ldefining/class/`with spaces`;->`fieldName with spaces`:Lfield/`type with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_enum_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(new ImmutableEnumEncodedValue(getFieldReferenceWithSpaces()));

        Assert.assertEquals(
                ".enum Ldefining/class/`with spaces`;->`fieldName with spaces`:Lfield/`type with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_method_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(new ImmutableMethodEncodedValue(getMethodReferenceWithSpaces()));

        Assert.assertEquals(
                "Ldefining/class/`with spaces`;->`methodName with spaces`(" +
                        "L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_type_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(new ImmutableTypeEncodedValue("Ltest/type with spaces;"));

        Assert.assertEquals(
                "Ltest/`type with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_methodType_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(new ImmutableMethodTypeEncodedValue(getMethodProtoReferenceWithSpaces()));

        Assert.assertEquals(
                "(L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_methodHandle_withSpaces() throws IOException {
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(
                new ImmutableMethodHandleEncodedValue(getMethodHandleReferenceForMethodWithSpaces()));

        Assert.assertEquals(
                "invoke-instance@Ldefining/class/`with spaces`;->`methodName with spaces`(" +
                        "L`param with spaces 1`;L`param with spaces 2`;)Lreturn/type/`with spaces`;",
                output.toString());
    }

    @Test
    public void testWriteEncodedValue_char_normal() throws IOException {
        Assert.assertEquals("'&'", performWriteChar('&'));
        Assert.assertEquals("'\\\\'", performWriteChar('\\'));
        Assert.assertEquals("'\\n'", performWriteChar('\n'));
        Assert.assertEquals("'\\u7777'", performWriteChar('\u7777'));
    }

    private String performWriteChar(char c) throws IOException {
        output = new StringWriter();
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeEncodedValue(new ImmutableCharEncodedValue(c));
        writer.close();
        return output.toString();
    }

    @Test
    public void testWriteUnsignedLongAsHex() throws IOException {
        Assert.assertEquals("ffffffffffffffff", performWriteUnsignedLongAsHex(-1));
        Assert.assertEquals("7fffffff", performWriteUnsignedLongAsHex(Integer.MAX_VALUE));
        Assert.assertEquals("ffffffff80000000", performWriteUnsignedLongAsHex(Integer.MIN_VALUE));
        Assert.assertEquals("0", performWriteUnsignedLongAsHex(0));
        Assert.assertEquals("1", performWriteUnsignedLongAsHex(1));

        Assert.assertEquals("80000000", performWriteUnsignedLongAsHex(((long) Integer.MAX_VALUE) + 1));
        Assert.assertEquals("ffffffff7fffffff", performWriteUnsignedLongAsHex(((long) Integer.MIN_VALUE) - 1));

        Assert.assertEquals("7fffffffffffffff", performWriteUnsignedLongAsHex(Long.MAX_VALUE));
        Assert.assertEquals("8000000000000000", performWriteUnsignedLongAsHex(Long.MIN_VALUE));
    }

    private String performWriteUnsignedLongAsHex(long value) throws IOException {
        output = new StringWriter();
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeUnsignedLongAsHex(value);
        writer.close();
        return output.toString();
    }

    @Test
    public void testWriteSignedLongAsDec() throws IOException {
        Assert.assertEquals("-1", performWriteSignedLongAsDec(-1));
        Assert.assertEquals("2147483647", performWriteSignedLongAsDec(Integer.MAX_VALUE));
        Assert.assertEquals("-2147483648", performWriteSignedLongAsDec(Integer.MIN_VALUE));
        Assert.assertEquals("0", performWriteSignedLongAsDec(0));
        Assert.assertEquals("1", performWriteSignedLongAsDec(1));

        Assert.assertEquals("2147483648", performWriteSignedLongAsDec(((long) Integer.MAX_VALUE) + 1));
        Assert.assertEquals("-2147483649", performWriteSignedLongAsDec(((long) Integer.MIN_VALUE) - 1));

        Assert.assertEquals("9223372036854775807", performWriteSignedLongAsDec(Long.MAX_VALUE));
        Assert.assertEquals("-9223372036854775808", performWriteSignedLongAsDec(Long.MIN_VALUE));
    }

    private String performWriteSignedLongAsDec(long value) throws IOException {
        output = new StringWriter();
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeSignedLongAsDec(value);
        writer.close();
        return output.toString();
    }

    @Test
    public void testWriteSignedIntAsDec() throws IOException {
        Assert.assertEquals("-1", performWriteSignedIntAsDec(-1));
        Assert.assertEquals("2147483647", performWriteSignedIntAsDec(Integer.MAX_VALUE));
        Assert.assertEquals("-2147483648", performWriteSignedIntAsDec(Integer.MIN_VALUE));
        Assert.assertEquals("0", performWriteSignedIntAsDec(0));
        Assert.assertEquals("1", performWriteSignedIntAsDec(1));
    }

    private String performWriteSignedIntAsDec(int value) throws IOException {
        output = new StringWriter();
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeSignedIntAsDec(value);
        writer.close();
        return output.toString();
    }

    @Test
    public void testWriteUnsignedIntAsDec() throws IOException {
        Assert.assertEquals("4294967295", performWriteUnsignedIntAsDec(-1));
        Assert.assertEquals("2147483647", performWriteUnsignedIntAsDec(Integer.MAX_VALUE));
        Assert.assertEquals("2147483648", performWriteUnsignedIntAsDec(Integer.MIN_VALUE));
        Assert.assertEquals("0", performWriteUnsignedIntAsDec(0));
        Assert.assertEquals("1", performWriteUnsignedIntAsDec(1));
    }

    private String performWriteUnsignedIntAsDec(int value) throws IOException {
        output = new StringWriter();
        BaksmaliWriter writer = new BaksmaliWriter(output);

        writer.writeUnsignedIntAsDec(value);
        writer.close();
        return output.toString();
    }

    @Test
    public void testWriteSimpleName_withDex042AndAngleBrackets() throws IOException {
        Assert.assertEquals("`<init>`", performWriteSimpleName("<init>"));
        Assert.assertEquals("`<clinit>`", performWriteSimpleName("<clinit>"));
        Assert.assertEquals("`<foo>`", performWriteSimpleName("<foo>"));
        Assert.assertEquals("`a<b`", performWriteSimpleName("a<b"));
        Assert.assertEquals("`a>b`", performWriteSimpleName("a>b"));
        Assert.assertEquals("`foo(bar)+1`", performWriteSimpleName("foo(bar)+1"));
        Assert.assertEquals("`a\\nb\\`c\\\\d\\u0001`", performWriteSimpleName("a\nb`c\\d\u0001"));

        BaksmaliWriter writer = new BaksmaliWriter(output);
        writer.writeFieldDescriptor(new ImmutableFieldReference(
                "Lpkg/<Class>/Bar<1>;", "field<1>", "Lpkg/Type>2;"));
        Assert.assertEquals("Lpkg/`<Class>`/`Bar<1>`;->`field<1>`:Lpkg/`Type>2`;",
                output.toString());
    }

    @Test
    public void testWriteSimpleName_invalid() throws IOException {
        String[] invalidNames = new String[] {
                "", "a.b", "a;b", "a[b", "a/b", "a\u0000b", "a b.c", "\ud800", "\udc00"
        };
        for (String name : invalidNames) {
            try {
                performWriteSimpleName(name);
                Assert.fail("Expected IllegalArgumentException for: " + name);
            } catch (IllegalArgumentException expected) {
                // expected
            }
        }
    }

    @Test
    public void testWriteMethodName_specialAndDex042() throws IOException {
        Assert.assertEquals("<init>", performWriteMethodName("<init>"));
        Assert.assertEquals("<clinit>", performWriteMethodName("<clinit>"));
        Assert.assertEquals("`foo(bar)+1`", performWriteMethodName("foo(bar)+1"));

        BaksmaliWriter writer = new BaksmaliWriter(output);
        writer.writeMethodDescriptor(new ImmutableMethodReference(
                "Lpkg/<Class>;", "<init>", ImmutableList.of("I"), "V"));
        Assert.assertEquals("Lpkg/`<Class>`;-><init>(I)V", output.toString());
    }

    @Test
    public void testWriteMethodName_invalid() throws IOException {
        String[] invalidMethodNames = new String[] {
                "", "<foo>", "a<b", "a>b", "<init>x", "x<clinit>",
                "a.b", "a;b", "a[b", "a/b", "a\u0000b", "a b<c", "\ud800", "\udc00"
        };
        for (String name : invalidMethodNames) {
            try {
                performWriteMethodName(name);
                Assert.fail("Expected IllegalArgumentException for: " + name);
            } catch (IllegalArgumentException expected) {
                // expected
            }
        }
    }

    @Test
    public void testRoundtrip_dex042SimpleName() throws Exception {
        String smali = "" +
                ".class public abstract Lpkg/`<Foo>`/`Bar<1>(x)`;\n" +
                ".super Ljava/lang/Object;\n" +
                ".field public static `<init>`:I\n" +
                ".field public static `a\\nb\\`c\\\\d\\u0001`:Ljava/lang/String;\n" +
                ".field public static `field<1>`:I\n" +
                ".method static constructor <clinit>()V\n" +
                "    .registers 0\n" +
                "    return-void\n" +
                ".end method\n" +
                ".method public constructor <init>()V\n" +
                "    .registers 1\n" +
                "    invoke-direct {p0}, Ljava/lang/Object;-><init>()V\n" +
                "    return-void\n" +
                ".end method\n" +
                ".method public static `foo(bar)+1`()V\n" +
                "    .registers 0\n" +
                "    return-void\n" +
                ".end method\n" +
                ".method public abstract `abs(1)`()Lpkg/`<Foo>`/`Bar<1>(x)`;\n" +
                ".end method\n";
        BaksmaliOptions options = new BaksmaliOptions();
        options.apiLevel = 38;
        BaksmaliTestUtils.assertSmaliCompiledEquals(smali, smali, options, true);
    }

    private String performWriteSimpleName(String name) throws IOException {
        StringWriter sw = new StringWriter();
        BaksmaliWriter writer = new BaksmaliWriter(sw);
        writer.writeSimpleName(name);
        return sw.toString();
    }

    private String performWriteMethodName(String name) throws IOException {
        StringWriter sw = new StringWriter();
        BaksmaliWriter writer = new BaksmaliWriter(sw);
        writer.writeMethodName(name);
        return sw.toString();
    }

    private ImmutableMethodReference getMethodReferenceWithSpaces() {
        return new ImmutableMethodReference(
                "Ldefining/class/with spaces;",
                "methodName with spaces",
                ImmutableList.of("Lparam with spaces 1;", "Lparam with spaces 2;"),
                "Lreturn/type/with spaces;");
    }

    private ImmutableMethodProtoReference getMethodProtoReferenceWithSpaces() {
        return new ImmutableMethodProtoReference(
                ImmutableList.of("Lparam with spaces 1;", "Lparam with spaces 2;"),
                "Lreturn/type/with spaces;");
    }

    private ImmutableFieldReference getFieldReferenceWithSpaces() {
        return new ImmutableFieldReference(
                "Ldefining/class/with spaces;",
                "fieldName with spaces",
                "Lfield/type with spaces;");
    }

    private MethodHandleReference getMethodHandleReferenceForFieldWithSpaces() {
        return new ImmutableMethodHandleReference(
                MethodHandleType.INSTANCE_GET,
                getFieldReferenceWithSpaces());
    }


    private ImmutableMethodHandleReference getMethodHandleReferenceForMethodWithSpaces() {
        return new ImmutableMethodHandleReference(
                MethodHandleType.INVOKE_INSTANCE,
                getMethodReferenceWithSpaces());
    }

    private MethodHandleReference getInvokeStaticMethodHandleReferenceForMethodWithSpaces() {
        return new ImmutableMethodHandleReference(
                MethodHandleType.INVOKE_STATIC,
                getMethodReferenceWithSpaces());
    }
}
