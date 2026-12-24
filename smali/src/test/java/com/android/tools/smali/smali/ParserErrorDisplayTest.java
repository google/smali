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

import org.antlr.runtime.CommonToken;
import org.antlr.runtime.CommonTokenStream;
import org.antlr.runtime.RecognitionException;
import org.antlr.runtime.Token;
import org.antlr.runtime.TokenSource;
import org.junit.Assert;
import org.junit.Test;

import java.io.StringReader;

public class ParserErrorDisplayTest {

    // Regression test for https://github.com/google/smali/issues/98
    // With verbose error reporting enabled, a syntax error whose error token is EOF used to throw
    // ArrayIndexOutOfBoundsException from smaliParser.getTokenErrorDisplay(), instead of reporting
    // a normal syntax error.
    @Test
    public void testEofErrorWithVerboseErrorsDoesNotThrow() throws RecognitionException {
        String invalidSmali =
                ".class public LBad;\n" +
                ".super Ljava/lang/Object;\n" +
                "\n" +
                ".method public foo()V\n" +
                "    .registers 1\n" +
                "    return-void\n" +
                ".end methodX\n";

        LexerErrorInterface lexer = new smaliFlexLexer(new StringReader(invalidSmali), 15);
        CommonTokenStream tokens = new CommonTokenStream((TokenSource) lexer);

        smaliParser parser = new smaliParser(tokens);
        parser.setVerboseErrors(true);
        parser.setApiLevel(15);

        parser.smali_file();

        Assert.assertTrue(parser.getNumberOfSyntaxErrors() > 0);
    }

    // Regression test for https://github.com/google/smali/issues/98
    // Asserts the actual display text for an EOF token, so a change that stops throwing but
    // returns something other than "<EOF>" (e.g. an empty or null type name) would still be caught.
    @Test
    public void testGetTokenErrorDisplayForEofTokenIsVerbose() {
        smaliParser parser = new smaliParser(null);
        parser.setVerboseErrors(true);

        CommonToken eofToken = new CommonToken(Token.EOF, "");
        eofToken.setTokenIndex(0);
        eofToken.setStartIndex(0);
        eofToken.setStopIndex(-1);
        eofToken.setLine(1);
        eofToken.setCharPositionInLine(0);

        String display = parser.getTokenErrorDisplay(eofToken);

        Assert.assertTrue("expected display to contain <EOF>, but was: " + display,
                display.contains("<EOF>"));
    }
}
