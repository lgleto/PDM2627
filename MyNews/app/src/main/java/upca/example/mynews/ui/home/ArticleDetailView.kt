package upca.example.mynews.ui.home

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import upca.example.mynews.R
import upca.example.mynews.helpers.AppDatabase
import upca.example.mynews.ui.theme.MyNewsTheme

@Composable
fun ArticleDetailView (
    modifier: Modifier = Modifier,
    url : String = ""
){

     val context = LocalContext.current
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomEnd
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = WebViewClient()
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.builtInZoomControls = true
                    settings.setSupportZoom(true)
                }
            },
            update = { webView ->
                webView.loadUrl(url)
            }
        )

        Button(
            modifier = Modifier.size(82.dp)
                .padding(8.dp),
            onClick = {

                GlobalScope.launch(Dispatchers.IO) {

                    val article = AppDatabase
                        .getInstance(context)
                        ?.articleDao()
                        ?.getByUrl(url)

                    article?.let {
                        article.isFavorite = true
                        AppDatabase
                            .getInstance(context)
                            ?.articleDao()
                            ?.insert(article)
                    }


                }



            }
        ){
            Icon(
                painter = painterResource(R.drawable.heart_solid_full),
                contentDescription = "Favorite"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ArticleDetailViewPreview() {
    MyNewsTheme {
        ArticleDetailView()
    }
}