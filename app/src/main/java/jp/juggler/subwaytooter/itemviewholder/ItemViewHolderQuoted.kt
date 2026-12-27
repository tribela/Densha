package jp.juggler.subwaytooter.itemviewholder

import android.text.SpannableStringBuilder
import android.view.View
import jp.juggler.subwaytooter.R
import jp.juggler.subwaytooter.action.resolveQuoteUrl
import jp.juggler.subwaytooter.api.entity.TootStatus
import jp.juggler.subwaytooter.calcIconRound
import jp.juggler.subwaytooter.column.isConversation
import jp.juggler.subwaytooter.column.isQuotedStatusMuted
import jp.juggler.subwaytooter.table.daoMediaShown
import jp.juggler.util.log.showToast
import jp.juggler.util.ui.attrColor
import jp.juggler.util.ui.vg

// 引用された投稿をインラインのブロックで表示する (Mastodon 4.4+)
fun ItemViewHolder.showQuotedStatus(status: TootStatus) {

    val quoted = status.quote
    if (quoted == null) {
        if (status.quote_fallback_url != null) {
            showQuotedFallback(status)
        } else {
            clearQuotedStatus()
        }
        return
    }

    llQuoted.visibility = View.VISIBLE

    // プレースホルダ表示から切り替わった場合に備えてヘッダーを戻す
    ivQuotedAvatar.visibility = View.VISIBLE
    tvQuotedName.visibility = View.VISIBLE
    tvQuotedAcct.visibility = View.VISIBLE
    tvQuotedTime.visibility = View.VISIBLE
    tvQuotedContent.visibility = View.VISIBLE
    tvQuotedContent.setTextColor(colorTextContent)

    val whoRef = quoted.accountRef
    val who = whoRef.get()

    ivQuotedAvatar.setImageUrl(
        calcIconRound(ivQuotedAvatar.layoutParams),
        accessInfo.supplyBaseUrl(who.avatar_static),
        accessInfo.supplyBaseUrl(who.avatar),
    )

    quotedNameInvalidator.text = whoRef.decoded_display_name
    setAcct(tvQuotedAcct, accessInfo, who)
    tvQuotedTime.setTextColor(acctColor)
    showStatusTime(activity, tvQuotedTime, who, quoted)

    val spoiler = quoted.decoded_spoiler_text
    quotedContentInvalidator.text = when {
        spoiler.isNotEmpty() ->
            SpannableStringBuilder()
                .append(activity.getString(R.string.quoted_post_content_warning, spoiler))

        else -> quoted.decoded_content
    }
    tvQuotedContent.vg(spoiler.isNotEmpty() || quoted.decoded_content.isNotEmpty())

    showQuotedAttachments(quoted, hideMedia = spoiler.isNotEmpty())
}

private fun ItemViewHolder.clearQuotedStatus() {
    llQuoted.visibility = View.GONE
    ivQuotedThumbnails.forEach {
        it.setImageUrl(0f, null)
        it.visibility = View.GONE
    }
    quotedNameInvalidator.text = ""
    quotedContentInvalidator.text = ""
}

// ミスキーの quote-inline など、引用先を本文にしか持たない投稿のプレースホルダ表示
private fun ItemViewHolder.showQuotedFallback(status: TootStatus) {
    llQuoted.visibility = View.VISIBLE

    ivQuotedAvatar.visibility = View.GONE
    tvQuotedName.visibility = View.GONE
    tvQuotedAcct.visibility = View.GONE
    tvQuotedTime.visibility = View.GONE
    llQuotedMedia.visibility = View.GONE
    ivQuotedThumbnails.forEach {
        it.setImageUrl(0f, null)
        it.visibility = View.GONE
    }
    quotedNameInvalidator.text = ""

    val (textRes, color) = when {
        status.quote_fallback_muted ->
            R.string.muted_quote to colorTextContent

        status.quote_fallback_resolving ->
            R.string.quote_loading to colorTextContent

        else ->
            R.string.show_quoted_post to activity.attrColor(R.attr.colorLink)
    }
    tvQuotedContent.setTextColor(color)
    // ミュートされた引用ではリンク先も見せない
    val url = status.quote_fallback_url
    quotedContentInvalidator.text = when {
        url == null || status.quote_fallback_muted -> activity.getString(textRes)
        else -> activity.getString(textRes) + "\n" + url
    }
}

// 本文中の quote-inline から引用先を解決する。結果は status.quote に反映する
fun ItemViewHolder.resolveQuoteFallback(status: TootStatus, notifyError: Boolean) {
    val url = status.quote_fallback_url ?: return
    if (status.quote != null ||
        status.quote_fallback_muted ||
        status.quote_fallback_resolving
    ) {
        return
    }
    status.quote_fallback_resolving = true
    if (statusShowing === status) showQuotedStatus(status)

    activity.resolveQuoteUrl(accessInfo, url) { quoted, error ->
        status.quote_fallback_resolving = false
        when {
            quoted != null -> {
                status.quote_fallback_failed = false
                if (column.isQuotedStatusMuted(quoted)) {
                    status.quote_fallback_muted = true
                } else {
                    status.quote = quoted
                }
            }

            error != null -> {
                status.quote_fallback_failed = true
                if (notifyError) activity.showToast(true, error)
            }
        }
        if (statusShowing === status) showQuotedStatus(status)
    }
}

// 会話カラムでトゥートを開いたときだけ引用を自動で解決する (タイムラインではタップ時のみ)
fun ItemViewHolder.autoResolveQuoteFallback(status: TootStatus) {
    if (!column.isConversation || !status.conversation_main) return
    // シード表示中にも解決を始めると、ロード完了後に置き換わる別インスタンスでもう一度リクエストしてしまう
    if (column.bInitialLoading) return
    if (status.quote != null || status.quote_fallback_url == null) return
    if (status.quote_fallback_resolving ||
        status.quote_fallback_failed ||
        status.quote_fallback_muted
    ) {
        return
    }
    resolveQuoteFallback(status, notifyError = false)
}

private fun ItemViewHolder.showQuotedAttachments(quoted: TootStatus, hideMedia: Boolean) {
    val list = quoted.media_attachments
    val shown = when {
        hideMedia -> false
        list.isNullOrEmpty() -> false
        else -> {
            // メディアを隠す設定やNSFW指定を尊重する
            val defaultShown = when {
                column.hideMediaDefault -> false
                accessInfo.dontHideNsfw -> true
                else -> !quoted.sensitive
            }
            daoMediaShown.isShown(quoted, defaultShown)
        }
    }

    llQuotedMedia.vg(shown)

    val visibleCount = if (shown) {
        list.orEmpty().take(ItemViewHolder.QUOTED_MEDIA_VIEW_COUNT)
            .count { !it.urlForThumbnail().isNullOrEmpty() }
    } else {
        0
    }

    ivQuotedThumbnails.forEachIndexed { idx, iv ->
        val url = if (shown) list?.getOrNull(idx)?.urlForThumbnail() else null
        val lp = iv.layoutParams as android.widget.LinearLayout.LayoutParams
        if (visibleCount == 1) {
            lp.width = lp.height
            lp.weight = 0f
        } else {
            lp.width = 0
            lp.weight = 1f
        }
        iv.layoutParams = lp
        if (url.isNullOrEmpty()) {
            iv.setImageUrl(0f, null)
            iv.visibility = View.GONE
        } else {
            iv.visibility = View.VISIBLE
            iv.setImageUrl(0f, accessInfo.supplyBaseUrl(url), accessInfo.supplyBaseUrl(url))
        }
    }
}
