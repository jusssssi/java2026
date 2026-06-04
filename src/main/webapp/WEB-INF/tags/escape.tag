<%@ tag body-content="empty" %>
<%@ attribute name="value" required="true" type="java.lang.String" %>
<%= org.apache.commons.text.StringEscapeUtils.escapeHtml4(value) %>