package com.readrops.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.readrops.app.item.ItemScreenPage
import com.readrops.app.timelime.components.RegularTimelineItem
import com.readrops.app.timelime.components.itemWithFeed
import com.readrops.app.util.theme.ReadropsTheme
import com.readrops.db.entities.Folder
import com.readrops.db.entities.Item
import java.time.LocalDateTime

class OledPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        val story = itemWithFeed.copy(
            feedName = "Field Notes",
            feedIconUrl = null,
            folder = Folder(name = "Science"),
            item = Item(
                title = "What the night sky reveals",
                author = "Field Notes",
                pubDate = LocalDateTime.of(2026, 11, 28, 8, 0),
                readTime = 4.0,
                content = "<p>As the last light fades, the faintest stars begin to appear. After a few quiet minutes, the sky looks different.</p><blockquote><p>Give your eyes time to settle into the dark.</p></blockquote><p>A simple observing log can be as short as one line:</p><pre><code>21:16   Orion   clear sky</code></pre><p>Return to the same spot a week later and compare your notes.</p>"
            )
        )
        setContent {
            ReadropsTheme(useDarkTheme = true, useOledTheme = true) {
                if (intent.getBooleanExtra("reader", false)) {
                    ItemScreenPage(story, remember { SnackbarHostState() }, {}, {}, {}, {}, {}, {})
                } else {
                    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Articles", color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
                        RegularTimelineItem(story, {}, {}, {})
                        RegularTimelineItem(story.copy(feedName = "City Journal", folder = Folder(name = "Local"),
                            isRead = true, item = story.item.copy(title = "A second life for the old station")), {}, {}, {})
                        RegularTimelineItem(story.copy(feedName = "The Weekend", folder = Folder(name = "Culture"),
                            isStarred = true, item = story.item.copy(title = "Inside the printmaker’s workshop")), {}, {}, {})
                    }
                }
            }
        }
    }
}
