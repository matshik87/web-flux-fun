package org.reflux.util.formatter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.format.Formatter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateFormatter implements Formatter<Date> {
    private final String format;

    public DateFormatter(String format) {
        this.format = format;
    }

    @Override
    public Date parse(String s, Locale locale) throws ParseException {
        return getDateFormat(locale).parse(s);
    }

    @Override
    public String print(Date date, Locale locale) {
        return getDateFormat(locale).format(date);
    }

    private java.text.DateFormat getDateFormat(Locale locale) {
        if (StringUtils.isNotBlank(format)) {
            return new SimpleDateFormat(format, locale);
        }
        return SimpleDateFormat.getDateInstance(SimpleDateFormat.MEDIUM, locale);
    }
}
