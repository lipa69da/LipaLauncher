package com.lipa.lipalauncher

import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.ImageView
import android.graphics.drawable.Drawable

private const val TAG = "LipaLauncherActivity"
class LipaLauncherActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lipa_launcher)
        recyclerView = findViewById(R.id.app_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)
        setupAdapter()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.app_recycler_view)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private fun setupAdapter() {
        val startupIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

        val activities =
            packageManager.queryIntentActivities(startupIntent, 0)
        activities.sortWith(Comparator { a, b
            ->
            String.CASE_INSENSITIVE_ORDER.compare(
                a.loadLabel(packageManager).toString(),
                b.loadLabel(packageManager).toString()
            )
        })
        Log.i(TAG, "Found ${activities.size} activities")
        recyclerView.adapter =
            ActivityAdapter(activities)
    }

    private class ActivityHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView), View.OnClickListener {

        //private val nameTextView = itemView as TextView
        private val nameTextView = itemView.findViewById<TextView>(R.id.app_name)
        private val iconImageView = itemView.findViewById<ImageView>(R.id.app_icon)

        private lateinit var resolveInfo: ResolveInfo

        init {
            //nameTextView.setOnClickListener(this)
            itemView.setOnClickListener(this)
        }

        fun bindActivity(resolveInfo: ResolveInfo) {
            this.resolveInfo = resolveInfo
            val packageManager =
                itemView.context.packageManager
            val appName =
                resolveInfo.loadLabel(packageManager).toString()
            nameTextView.text = appName
            val appIcon = resolveInfo.loadIcon(packageManager)
            iconImageView.setImageDrawable(appIcon)
        }

        override fun onClick(view: View) {
            val activityInfo =
                resolveInfo.activityInfo

            val intent =
                Intent(Intent.ACTION_MAIN).apply {
                    setClassName(activityInfo.applicationInfo.packageName,
                        activityInfo.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }

            val context = view.context
            context.startActivity(intent)
        }
    }

    private class ActivityAdapter(val activities: List<ResolveInfo>) :
        RecyclerView.Adapter<ActivityHolder>() {

        override fun
                onCreateViewHolder(container: ViewGroup,
                                   viewType: Int):
                ActivityHolder {
            val layoutInflater =
                LayoutInflater.from(container.context)
            val view = layoutInflater
                .inflate(R.layout.list_item_activity, container, false)
            return ActivityHolder(view)
        }

        override fun onBindViewHolder(holder:
                                      ActivityHolder, position: Int) {
            val resolveInfo =
                activities[position]
            holder.bindActivity(resolveInfo)
        }

        override fun getItemCount(): Int {
            return activities.size
        }
    }
}