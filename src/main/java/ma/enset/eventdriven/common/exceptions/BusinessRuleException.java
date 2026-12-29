package ma.enset.eventdriven.common.exceptions;

import org.axonframework.commandhandling.CommandExecutionException;

/** Une règle métier de l'agrégat a refusé la commande. */
public class BusinessRuleException extends CommandExecutionException {

    public BusinessRuleException(String message) {
        super(message, null, ErrorCode.BUSINESS_RULE);
    }
}
