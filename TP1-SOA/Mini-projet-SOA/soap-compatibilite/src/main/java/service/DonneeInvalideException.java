package service;

import jakarta.xml.ws.WebFault;

/**
 * Exception métier déclarée dans le contrat : Jakarta XML Web Services la décrit dans le WSDL
 * (élément <fault>) et la transforme en SOAP Fault dans la réponse :
 *
 * <S:Fault>
 *   <faultcode>S:Server</faultcode>
 *   <faultstring>Groupe sanguin invalide 'C+' ...</faultstring>
 *   <detail><ns2:DonneeInvalideFault>...</ns2:DonneeInvalideFault></detail>
 * </S:Fault>
 */
@WebFault(name = "DonneeInvalideFault")
public class DonneeInvalideException extends Exception {

    public DonneeInvalideException(String message) {
        super(message);
    }
}
