package utils

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

class FailureUtils {

  @Keyword
  def markFailAndStop(String message, boolean takeScreenshot = true) {
    if (takeScreenshot) {
      try {
        WebUI.takeScreenshot()
      } catch (Exception e) {
        KeywordUtil.logInfo('Screenshot failed: ' + e.getMessage())
      }
    }
    KeywordUtil.markFailedAndStop(message)
  }
}
