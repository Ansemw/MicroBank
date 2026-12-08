package com.microbank.cards.validation;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.math.BigDecimal;

/**
 * Accepts only JSON numbers for a BigDecimal field, so strings such as "100" are not converted.
 */
public class NumericBigDecimalDeserializer extends ValueDeserializer<BigDecimal> {

    @Override
    public BigDecimal deserialize(JsonParser parser, DeserializationContext context) {
        if (!parser.currentToken().isNumeric())
            return context.reportInputMismatch(BigDecimal.class, "Value must be a number");
        return parser.getDecimalValue();
    }
}
