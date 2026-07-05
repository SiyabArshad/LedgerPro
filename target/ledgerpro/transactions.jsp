<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Ledger - LedgerPro</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
    <div class="topbar">
        <a href="index.jsp" class="wordmark">Ledger<span>Pro</span></a>
        <nav class="topnav">
            <a href="accounts">Accounts</a>
            <a href="transactions" class="active">Ledger</a>
        </nav>
    </div>

    <div class="page">
        <div class="ledger-sheet">
            <p class="eyebrow">Transaction log</p>
            <h1>Ledger</h1>

            <c:if test="${not empty error}">
                <p class="error">${error}</p>
            </c:if>

            <table>
                <tr>
                    <th>Date</th>
                    <th>Description</th>
                    <th>Debit</th>
                    <th>Credit</th>
                    <th class="amount">Amount</th>
                </tr>
                <c:forEach var="t" items="${transactions}">
                    <tr>
                        <td>${t.txnDate}</td>
                        <td>${t.description}</td>
                        <td>${t.debitAccountName}</td>
                        <td>${t.creditAccountName}</td>
                        <td class="amount"><fmt:formatNumber value="${t.amount}" type="currency" currencySymbol="$"/></td>
                    </tr>
                </c:forEach>
            </table>

            <h2>Record a transaction</h2>
            <form method="post" action="transactions">
                <label class="full">Description
                    <input type="text" name="description" placeholder="e.g. Client payment received" required>
                </label>
                <label>Debit account
                    <select name="debitAccountId">
                        <c:forEach var="acc" items="${accounts}">
                            <option value="${acc.id}">${acc.name} (${acc.type})</option>
                        </c:forEach>
                    </select>
                </label>
                <label>Credit account
                    <select name="creditAccountId">
                        <c:forEach var="acc" items="${accounts}">
                            <option value="${acc.id}">${acc.name} (${acc.type})</option>
                        </c:forEach>
                    </select>
                </label>
                <label class="full">Amount
                    <input type="number" step="0.01" name="amount" placeholder="0.00" required>
                </label>
                <button type="submit">Record entry</button>
            </form>
        </div>
    </div>
</body>
</html>
