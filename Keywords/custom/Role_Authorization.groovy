package custom

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testdata.TestDataFactory
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import login.MS_Login

/**
 * Matrix format supported:
 * Columns: MenuLabel | PageTitle | <Role 1> | <Role 2> | ...
 * Each role column contains Yes/No (or True/False, 1/0).
 */
class Role_Authorization {

  @Keyword
  def verifyRoleMenuAndPageTitle(
      String usersDataId = 'Data Files/D365_User',
      String userRolesDataId = 'Data Files/D365_UserRole',
      int pageLoadTimeout = 30,
      int menuPresentTimeout = 5,
      int titleWaitSeconds = 10,

      // Users sheet column names
      String userRoleCol = 'role',
      String userNameCol = 'username',
      // FIX: align with your actual Excel header
      String userPwdEncryptedCol = 'encryptedpassword',

      // Matrix sheet column names (Excel headers)
      String menuLabelCol = 'MenuLabel',
      String pageTitleCol = 'PageTitle'
  ) {

    TestData usersTd = TestDataFactory.findTestData(usersDataId)
    TestData matrixTd = TestDataFactory.findTestData(userRolesDataId)

    if (usersTd == null) {
      KeywordUtil.markFailedAndStop("Users test data not found: ${usersDataId}")
    }
    if (matrixTd == null) {
      KeywordUtil.markFailedAndStop("UserRoles test data not found: ${userRolesDataId}")
    }

    int userRows = usersTd.getRowNumbers()
    int matrixRows = matrixTd.getRowNumbers()

    if (userRows <= 0) {
      KeywordUtil.markFailedAndStop("No rows in users data: ${usersDataId}")
    }
    if (matrixRows <= 0) {
      KeywordUtil.markFailedAndStop("No rows in user roles data: ${userRolesDataId}")
    }

    for (int u = 1; u <= userRows; u++) {
      String role = usersTd.getValue(userRoleCol, u)?.toString()?.trim()
      String username = usersTd.getValue(userNameCol, u)?.toString()?.trim()
      String passwordEnc = usersTd.getValue(userPwdEncryptedCol, u)?.toString()?.trim()

      if (!role || !username || !passwordEnc) {
        KeywordUtil.markFailed("Row ${u} in ${usersDataId} missing ${userRoleCol}/${userNameCol}/${userPwdEncryptedCol}")
        continue
      }

      KeywordUtil.logInfo("===== Login as role=${role}, user=${username} =====")

      WebUI.closeBrowser(FailureHandling.OPTIONAL)

      try {
        new MS_Login().doLogin(username, passwordEnc)

        for (int r = 1; r <= matrixRows; r++) {
          String menuLabel = matrixTd.getValue(menuLabelCol, r)?.toString()?.trim()
          String expectedTitle = matrixTd.getValue(pageTitleCol, r)?.toString()?.trim()

          if (!menuLabel) {
            KeywordUtil.markFailed("Matrix row ${r} missing column '${menuLabelCol}'")
            continue
          }
          if (!expectedTitle) {
            KeywordUtil.markFailed("Matrix row ${r} (menu='${menuLabel}') missing column '${pageTitleCol}'")
            continue
          }

          Object accessCell
          try {
            accessCell = matrixTd.getValue(role, r)
          } catch (Exception e) {
            KeywordUtil.markFailedAndStop(
              "Role '${role}' is not a column in ${userRolesDataId}. " +
              "Ensure the column header matches the exact role value from ${usersDataId}."
            )
          }

          boolean shouldHaveMenu = parseYesNo(accessCell)
          if (!shouldHaveMenu) {
            continue
          }

          KeywordUtil.logInfo("[${role}] Required menu='${menuLabel}' => expectedTitle='${expectedTitle}'")

          TestObject menuObj = buildMenuByLabel(menuLabel)

          boolean menuPresent = WebUI.verifyElementPresent(menuObj, menuPresentTimeout, FailureHandling.OPTIONAL)
          if (!menuPresent) {
            WebUI.takeScreenshot(FailureHandling.OPTIONAL)
            KeywordUtil.markFailed("[${role}] Missing required menu item: '${menuLabel}'")
            continue
          }

          WebUI.click(menuObj, FailureHandling.OPTIONAL)
          WebUI.waitForPageLoad(pageLoadTimeout, FailureHandling.OPTIONAL)

          boolean titleOk = waitForTitle(expectedTitle, titleWaitSeconds)
          if (!titleOk) {
            String actualTitle = safeGetTitle()
            WebUI.takeScreenshot(FailureHandling.OPTIONAL)
            KeywordUtil.markFailed(
              "[${role}] Title mismatch after clicking '${menuLabel}'. " +
              "Expected='${expectedTitle}' Actual='${actualTitle}'"
            )
            continue
          }

          KeywordUtil.logInfo("[${role}] PASS - '${menuLabel}' navigated with correct title '${expectedTitle}'")
        }

      } finally {
        WebUI.closeBrowser(FailureHandling.OPTIONAL)
      }
    }
  }

  private TestObject buildMenuByLabel(String menuLabel) {
    String textExpr = toXpathLiteral(menuLabel)
    String xpath = "//*[self::a or self::button or @role='menuitem'][normalize-space(.)=${textExpr}]"

    TestObject to = new TestObject('menu_' + menuLabel)
    to.addProperty('xpath', ConditionType.EQUALS, xpath)
    return to
  }

  private boolean waitForTitle(String expectedTitle, int seconds) {
    long end = System.currentTimeMillis() + (seconds * 1000L)
    while (System.currentTimeMillis() < end) {
      String actual = safeGetTitle()
      if ((actual ?: '').trim() == (expectedTitle ?: '').trim()) {
        return true
      }
      WebUI.delay(1)
    }
    return false
  }

  private String safeGetTitle() {
    try {
      return WebUI.getWindowTitle() ?: ''
    } catch (Exception e) {
      return ''
    }
  }

  private boolean parseYesNo(Object val) {
    String s = val?.toString()?.trim()?.toLowerCase()
    return (s in ['yes', 'y', 'true', '1'])
  }

  private String toXpathLiteral(String text) {
    if (text == null) return "''"
    if (!text.contains("'")) {
      return "'${text}'"
    }

    def parts = text.split("'")
    def items = []
    for (int i = 0; i < parts.size(); i++) {
      items.add("'${parts[i]}'")
      if (i < parts.size() - 1) {
        items.add('"\'"')
      }
    }
    return 'concat(' + items.join(',') + ')'
  }
}
