package org.reflux.util.formatter;

import org.springframework.format.AnnotationFormatterFactory;
import org.springframework.format.Parser;
import org.springframework.format.Printer;

import java.util.Date;
import java.util.Set;

public class DateFormatAnnotationFactory implements AnnotationFormatterFactory<DateFormat> {
    @Override
    public Set<Class<?>> getFieldTypes() {
        return Set.of(Date.class);
    }

    @Override
    public Printer<?> getPrinter(DateFormat dateFormat, Class<?> aClass) {
        return new DateFormatter(dateFormat.format());
    }

    @Override
    public Parser<?> getParser(DateFormat dateFormat, Class<?> aClass) {
        return new DateFormatter(dateFormat.format());
    }
}
