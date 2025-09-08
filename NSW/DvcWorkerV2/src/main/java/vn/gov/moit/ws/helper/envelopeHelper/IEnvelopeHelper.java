package vn.gov.moit.ws.helper.envelopeHelper;

import org.w3c.dom.Document;

import javax.xml.xpath.XPath;

public interface IEnvelopeHelper {
    <T> String objectToXml(Object obj, Class<T> clazz);

    <T> T xmlToObject(String xml, Class<T> tClass);

    String getValueFromXml(XPath xpath, Document doc, String key);
}
