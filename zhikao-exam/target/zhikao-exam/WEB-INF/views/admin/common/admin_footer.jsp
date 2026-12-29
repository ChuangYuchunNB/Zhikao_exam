<%@ page pageEncoding="UTF-8" %>
        </div>
    </div>
</div>
<c:if test="${not empty param.msg}">
    <div class="flash" id="flash">${fn:escapeXml(param.msg)}</div>
</c:if>
<script src="${ctx}/static/js/app.js"></script>
<script src="${ctx}/static/js/admin.js"></script>
</body>
</html>
