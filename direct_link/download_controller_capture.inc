  // titanium_direct_link: capture the direct link instead of downloading.
  if (download_item->GetState() == download::DownloadItem::IN_PROGRESS &&
      !download_item->IsTransient() && !download_item->IsTemporary() &&
      !download_item->IsSavePackageDownload() &&
      download_item->GetURL().SchemeIsHTTPOrHTTPS() &&
      download_item->GetMimeType() != "application/x-chrome-extension" &&
      !base::EndsWith(download_item->GetURL().path(), ".crx",
                      base::CompareCase::INSENSITIVE_ASCII)) {
    JNIEnv* env = base::android::AttachCurrentThread();
    Java_DownloadController_onDirectLinkCaptured(
        env,
        base::android::ConvertUTF8ToJavaString(env,
                                               download_item->GetURL().spec()),
        base::android::ConvertUTF8ToJavaString(
            env, download_item->GetSuggestedFilename()),
        base::android::ConvertUTF8ToJavaString(env,
                                               download_item->GetMimeType()),
        base::android::ConvertUTF8ToJavaString(
            env, download_item->GetReferrerUrl().spec()));
    ScheduleRemoveDownloadItem(download_item);
    download_item->RemoveObserver(this);
    return;
  }

