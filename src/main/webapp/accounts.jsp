<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Chart of Accounts - LedgerPro</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
    <div class="topbar">
        <a href="index.jsp" class="wordmark">Ledger<span>Pro</span></a>
        <nav class="topnav">
            <a href="accounts" class="active">Accounts</a>
            <a href="transactions">Ledger</a>
        </nav>
    </div>

    <div class="page">
        <div class="ledger-sheet">
            <p class="eyebrow">Chart of accounts</p>
            <h1>Balances</h1>

            <table>
                <tr>
                    <th>Account</th>
                    <th>Type</th>
                    <th class="amount">Balance</th>
                </tr>
                <c:forEach var="acc" items="${accounts}">
                    <tr>
                        <td>${acc.name}</td>
                        <td><span class="pill">${acc.type}</span></td>
                        <td class="amount"><fmt:formatNumber value="${acc.currentBalance}" type="currency" currencySymbol="$"/></td>
                    </tr>
                </c:forEach>
            </table>

            <h2>Add an account</h2>
            <form method="post" action="accounts">
                <label>Name
                    <input type="text" name="name" placeholder="e.g. Petty Cash" required>
                </label>
                <label>Type
                    <select name="type">
                        <option value="ASSET">Asset</option>
                        <option value="LIABILITY">Liability</option>
                        <option value="EQUITY">Equity</option>
                        <option value="INCOME">Income</option>
                        <option value="EXPENSE">Expense</option>
                    </select>
                </label>
                <label class="full">Opening balance
                    <input type="number" step="0.01" name="openingBalance" value="0" required>
                </label>
                <button type="submit">Add account</button>
            </form>
        </div>
    </div>
</body>
</html>
