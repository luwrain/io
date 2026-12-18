// SPDX-License-Identifier: BUSL-1.1
// Copyright 2012-2026 Michael Pozhidaev <msp@luwrain.org>

package org.luwrain.nlp.ru.spell;

import java.util.*;
import java.io.*;

import org.languagetool.*;
import org.languagetool.language.*;
import org.languagetool.rules.*;
import org.languagetool.rules.spelling.*;

import org.luwrain.core.*;
import org.luwrain.nlp.*;

public final class RuSpellChecker implements SpellChecker
{
    final JLanguageTool langTool;
    final Hunspell hunspell;
    final SpellExclusion exclusion;

    public RuSpellChecker(Luwrain luwrain)
    {
	this.langTool = new JLanguageTool(new Russian());
	final File
	hunspellDataDir = new File(new File(luwrain.getDir("DATA")), "hunspell"),
	dictFile = new File(hunspellDataDir, "ru_RU.dic"),
	affFile = new File(hunspellDataDir, "ru_RU.aff");
	this.hunspell = new Hunspell(dictFile.getAbsolutePath(), affFile.getAbsolutePath());
	this.exclusion = new SpellExclusion(luwrain);
	this.exclusion.load();
    }

    //Just for unit tests
RuSpellChecker()
    {
		this.langTool = new JLanguageTool(new Russian());
		this.hunspell = null;
		this.exclusion = null;
    }

    @Override public List<SpellProblem> check(String text)
    {
	final List<SpellProblem> res = new ArrayList<>();
	try {
	    final List<RuleMatch> m = langTool.check(text);
	    for(RuleMatch  mm: m)
		res.add(new Problem(mm));
	    return res;
	}
	catch(IOException e)
	{
	    throw new RuntimeException(e);
	}
    }

    @Override public List<String> suggestCorrections(String word)
    {
	if (hunspell == null)
	    throw new IllegalStateException("Hunspell not initialized");
return hunspell.suggest(word);
    }

    @Override public SpellExclusion getExclusion()
    {
	return exclusion;
    }
}
