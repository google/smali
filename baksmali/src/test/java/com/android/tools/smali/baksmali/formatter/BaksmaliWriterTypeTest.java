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

import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.List;

public class BaksmaliWriterTypeTest {

    @Test
    public void testWriteType_unquoted() throws IOException {
        String[] typeStrings = new String[] {
                "Ljava/lang/Object;",
                "Z",
                "B",
                "S",
                "C",
                "I",
                "J",
                "F",
                "D",
                "V",
                "[D",
                "[[D",
                "[Ljava/lang/Object;",
                "[[Ljava/lang/Object;",
                "LC;"
        };

        for (String typeString: typeStrings) {
            Assert.assertEquals(typeString, performWriteType(typeString));
        }
    }

    @Test
    public void testWriteType_withSpaces() throws IOException {
        Assert.assertEquals("Lmy/`pack age`/`class name`;",
                performWriteType("Lmy/pack age/class name;"));

        Assert.assertEquals("L` `;", performWriteType("L ;"));
        Assert.assertEquals("Lmy/` `/class;", performWriteType("Lmy/ /class;"));

        Assert.assertEquals("L` `;", performWriteType("L ;"));

        Assert.assertEquals("L` ab`;", performWriteType("L ab;"));
        Assert.assertEquals("L`ab `;", performWriteType("Lab ;"));

        List<Character> spaceCharacters = Lists.newArrayList(
                '\u0020',
                '\u00A0',
                '\u1680',
                '\u202f',
                '\u205f',
                '\u3000');
        for (char c = 0x2000; c <= 0x200a; c++) {
            spaceCharacters.add(c);
        }

        for (char c: spaceCharacters) {
            Assert.assertEquals(
                    String.format("Error while testing character \\u%04x", (int)c),
                    String.format("Lmy/`%c`/package;", c),
                    performWriteType(String.format("Lmy/%c/package;", c)));
        }
    }

    @Test
    public void testWriteType_withDex042Chars() throws IOException {
        Assert.assertEquals("Lmy/`class(name)+1`/`sub:type`;",
                performWriteType("Lmy/class(name)+1/sub:type;"));
        Assert.assertEquals("Lmy/`<class>`/`a>b`;",
                performWriteType("Lmy/<class>/a>b;"));
        Assert.assertEquals("Lmy/`\\u0001\\u0080\u200b\u2028\ufff0`/package;",
                performWriteType("Lmy/\u0001\u0080\u200b\u2028\ufff0/package;"));
        Assert.assertEquals("Lmy/`a\\bb\\tc\\nd\\fe\\rf\\`g\\\\h\\u007f`/package;",
                performWriteType("Lmy/a\bb\tc\nd\fe\rf`g\\h\u007f/package;"));
        Assert.assertEquals("Lmy/\ud800\udc00/package;",
                performWriteType("Lmy/\ud800\udc00/package;"));
    }

    @Test
    public void testWriteType_invalid() throws IOException {

        assertWriteTypeFails("L;");
        assertWriteTypeFails("H");
        assertWriteTypeFails("L/blah;");
        assertWriteTypeFails("La//b;");

        assertWriteTypeFails("La//b");
        assertWriteTypeFails("La//b ");

        assertWriteTypeFails("[");

        assertWriteTypeFails("[L");

        assertWriteTypeFails("[L ");

        assertWriteTypeFails("Lmy/a.b;");
        assertWriteTypeFails("Lmy/a[b;");
        assertWriteTypeFails("Lmy/a\u0000b;");
        assertWriteTypeFails("Lmy/\ud800;");
        assertWriteTypeFails("Lmy/\udc00;");
    }

    private void assertWriteTypeFails(String input) throws IOException {
        try {
            performWriteType(input);
            Assert.fail("Expected failure did not occur");
        } catch (IllegalArgumentException ex) {
            // expected exception
        }
    }

    private String performWriteType(String input) throws IOException {
        StringWriter stringWriter = new StringWriter();
        BaksmaliWriter writer = new BaksmaliWriter(stringWriter, null);
        writer.writeType(input);
        return stringWriter.toString();
    }
}
