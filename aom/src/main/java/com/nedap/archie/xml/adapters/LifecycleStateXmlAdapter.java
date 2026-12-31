package com.nedap.archie.xml.adapters;

import com.nedap.archie.base.terminology.TerminologyCode;
import jakarta.xml.bind.annotation.XmlAnyElement;
import jakarta.xml.bind.annotation.XmlMixed;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import org.w3c.dom.Element;

import java.util.Collections;
import java.util.List;

/**
 * JAXB adapter for lifecycle_state in XML.
 * <p>
 * Reads two XML representations, and writes the first:
 * 1. Current/simple text form: {@code <lifecycle_state>published</lifecycle_state>}
 * 2. Legacy form with code_string: {@code <lifecycle_state><code_string>published</code_string></lifecycle_state>}
 *
 * The adapter always returns the lifecycle state value as a plain String, regardless of the input format.
 */
public class LifecycleStateXmlAdapter extends XmlAdapter<LifecycleStateXmlAdapter.MixedHolder, String> {

    /**
     * Unmarshalls a lifecycle_state element to a String.
     *
     * @param holder the mixed content holder containing the element's content
     * @return the lifecycle state value as a trimmed String, or null if no value is found
     */
    @Override
    public String unmarshal(MixedHolder holder) {
        if (holder == null || holder.content == null || holder.content.isEmpty()) {
            return null;
        }

        TerminologyCode resultTerminologyCode = new TerminologyCode();

        for (Object o : holder.content) {
            if (o instanceof Element) {
                Element element = (Element) o;
                String elementName = element.getLocalName() != null ? element.getLocalName() : element.getNodeName();

                if ("code_string".equals(elementName)) {
                    String text = element.getTextContent();
                    return text != null ? text.trim() : null;
                }
            }
        }

        for (Object o : holder.content) {
            if (o instanceof String) {
                String text = ((String) o).trim();
                if (!text.isEmpty()) {
                    return text;
                }
            }
        }

        return null;
    }

    /**
     * Marshals a lifecycle state in the simple text form.
     *
     * @param v the lifecycle state
     * @return a holder with the state as its text content, or null if there is no state
     */
    @Override
    public MixedHolder marshal(String v) {
        if (v == null) {
            return null;
        }
        MixedHolder holder = new MixedHolder();
        holder.content = Collections.singletonList(v);
        return holder;
    }

    /**
     * Holder class for mixed XML content (text and elements).
     * <p>
     * Used by JAXB to capture both text nodes and child elements within the
     * lifecycle_state element. The content list may include whitespace strings
     * (from XML formatting) and Element objects.
     */
    @XmlRootElement(name = "lifecycle_state")
    public static class MixedHolder {
        @XmlMixed
        @XmlAnyElement(lax = true)
        public List<Object> content;
    }
}