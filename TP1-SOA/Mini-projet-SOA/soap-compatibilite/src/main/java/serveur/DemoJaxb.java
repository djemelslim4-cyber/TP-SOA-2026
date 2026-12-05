package serveur;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import metier.CompatibiliteSanguine;
import model.ResultatCompatibilite;

import java.io.StringReader;
import java.io.StringWriter;

/**
 * Démonstration isolée de JAXB : ce que le runtime SOAP fait automatiquement
 * pour placer un objet métier dans le corps (Body) du message SOAP.
 *   objet Java  --marshal-->  XML  --unmarshal-->  objet Java
 */
public class DemoJaxb {
    public static void main(String[] args) throws Exception {
        ResultatCompatibilite r = new CompatibiliteSanguine()
                .verifierCompatibilite("O-", "AB+", "globules_rouges");

        JAXBContext ctx = JAXBContext.newInstance(ResultatCompatibilite.class);

        Marshaller m = ctx.createMarshaller();
        m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        StringWriter xml = new StringWriter();
        m.marshal(r, xml);
        System.out.println("=== Objet Java -> XML (marshalling) ===");
        System.out.println(xml);

        Unmarshaller u = ctx.createUnmarshaller();
        ResultatCompatibilite copie = (ResultatCompatibilite) u.unmarshal(new StringReader(xml.toString()));
        System.out.println("=== XML -> Objet Java (unmarshalling) ===");
        System.out.println("compatible = " + copie.isCompatible() + " | " + copie.getExplication());
    }
}
