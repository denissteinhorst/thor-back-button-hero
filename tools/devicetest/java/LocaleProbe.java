// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Reads Android's decimal separator for the harness without changing the device's locale. */
public final class LocaleProbe {
    public static void main(String[] args) {
        System.out.println(DecimalFormatSymbols.getInstance(Locale.forLanguageTag(args[0])).getDecimalSeparator());
    }
}
