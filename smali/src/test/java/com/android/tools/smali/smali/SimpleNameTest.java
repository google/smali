/*
 * Copyright 2026, Google LLC
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 * Neither the name of Google LLC nor the names of its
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

package com.android.tools.smali.smali;

import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import org.antlr.runtime.RecognitionException;
import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class SimpleNameTest {

    @Test
    public void testDex042SimpleNameAndAngleBrackets() throws RecognitionException, IOException {
        ClassDef classDef = SmaliTestUtils.compileSmali("" +
                ".class public Lpkg/`<Foo>`/`Bar<1>(x)`;\n" +
                ".super Ljava/lang/Object;\n" +
                ".field public static `field<1>`:I\n" +
                ".field public static `<init>`:I\n" +
                ".field public static `a\\nb\\`c\\\\d\\u0001`:Ljava/lang/String;\n" +
                ".method public constructor <init>()V\n" +
                "    .registers 1\n" +
                "    invoke-direct {p0}, Ljava/lang/Object;-><init>()V\n" +
                "    return-void\n" +
                ".end method\n" +
                ".method static constructor <clinit>()V\n" +
                "    .registers 0\n" +
                "    return-void\n" +
                ".end method\n" +
                ".method public static `foo(bar)+1`()V\n" +
                "    .registers 0\n" +
                "    return-void\n" +
                ".end method\n", 38);

        Assert.assertEquals("Lpkg/<Foo>/Bar<1>(x);", classDef.getType());

        Set<String> fieldNames = new HashSet<>();
        for (Field field : classDef.getFields()) {
            fieldNames.add(field.getName());
        }
        Assert.assertTrue(fieldNames.contains("field<1>"));
        Assert.assertTrue(fieldNames.contains("<init>"));
        Assert.assertTrue(fieldNames.contains("a\nb`c\\d\u0001"));

        Set<String> methodNames = new HashSet<>();
        for (Method method : classDef.getMethods()) {
            methodNames.add(method.getName());
        }
        Assert.assertTrue(methodNames.contains("<init>"));
        Assert.assertTrue(methodNames.contains("<clinit>"));
        Assert.assertTrue(methodNames.contains("foo(bar)+1"));
    }

    @Test
    public void testInvalidMethodNameAngleBracketsRejected() throws Exception {
        String[] invalidSources = new String[] {
                ".class public LTest;\n" +
                ".super Ljava/lang/Object;\n" +
                ".method public static `foo<bar>`()V\n" +
                "    .registers 0\n" +
                "    return-void\n" +
                ".end method\n",

                ".class public LTest;\n" +
                ".super Ljava/lang/Object;\n" +
                ".method public static <foo>()V\n" +
                "    .registers 0\n" +
                "    return-void\n" +
                ".end method\n",

                ".class public LTest;\n" +
                ".super Ljava/lang/Object;\n" +
                ".method public static caller()V\n" +
                "    .registers 0\n" +
                "    invoke-static {}, LTest;->`a>b`()V\n" +
                "    return-void\n" +
                ".end method\n",
        };
        for (String src : invalidSources) {
            try {
                SmaliTestUtils.compileSmali(src, 38);
                Assert.fail("Expected compilation failure for:\n" + src);
            } catch (RuntimeException expected) {
                // expected
            }
        }
    }

    @Test
    public void testDex042CharsRejectedBelowApi38() throws Exception {
        String withSpaces = "" +
                ".class public L`has space`;\n" +
                ".super Ljava/lang/Object;\n";
        Assert.assertEquals("Lhas space;", SmaliTestUtils.compileSmali(withSpaces, 37).getType());

        String withDex042Chars = "" +
                ".class public L`has(paren)`;\n" +
                ".super Ljava/lang/Object;\n";
        try {
            SmaliTestUtils.compileSmali(withDex042Chars, 37);
            Assert.fail("Expected compilation failure for DEX 042 chars at API 37");
        } catch (RuntimeException expected) {
            // expected
        }
    }
}
