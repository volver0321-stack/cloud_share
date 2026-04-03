<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ include file="../header.html" %>

<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<table>
  <tr>
    <th>商品番号</th>
    <th>名前</th>
    <th>価格</th>
  </tr>
  <c:forEach var="product" items="${list}">
    <tr>
      <td>${product.id}</td>
      <td >${product.name}</td>
      <td>${product.price}円</td>
    </tr>
    
    <c:set var="totalCount" value="${totalCount + 1}" />
    <c:set var="totalPrice" value="${totalPrice + product.price}" />
  </c:forEach>
    <tr>
      <td>合計</td>
      <c:set var="money" value="1000000" />
      <td>${totalCount}個</td>
      <td><fmt:formatNumber value="${totalPrice}" type="number" pattern="###,###,##0" />円</td>
    </tr>
</table>
<%@ include file="../footer.html" %>