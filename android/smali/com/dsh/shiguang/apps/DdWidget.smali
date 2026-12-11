.class public Lcom/dsh/shiguang/apps/DdWidget;
.super Landroid/appwidget/AppWidgetProvider;
.source "DdWidget.java"


# static fields
.field static final ACTION_REFRESH:Ljava/lang/String; = "com.dsh.shiguang.apps.REFRESH"

.field private static final LAYOUT_ID:I = 0x7f030000

.field static final MINUTE:J = 0xea60L

.field static final MODE_BIRTH:I = 0x0

.field static final MODE_FEST:I = 0x1

.field static final REQ_MIDNIGHT:I = 0x5d0002

.field static final REQ_REPEAT:I = 0x5d0001

.field private static final WEEK:[Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .registers 3

    .line 23
    const/4 v0, 0x7

    new-array v0, v0, [Ljava/lang/String;

    const-string v1, "\u5468\u65e5"

    const/4 v2, 0x0

    aput-object v1, v0, v2

    const-string v1, "\u5468\u4e00"

    const/4 v2, 0x1

    aput-object v1, v0, v2

    const-string v1, "\u5468\u4e8c"

    const/4 v2, 0x2

    aput-object v1, v0, v2

    const-string v1, "\u5468\u4e09"

    const/4 v2, 0x3

    aput-object v1, v0, v2

    const-string v1, "\u5468\u56db"

    const/4 v2, 0x4

    aput-object v1, v0, v2

    const-string v1, "\u5468\u4e94"

    const/4 v2, 0x5

    aput-object v1, v0, v2

    const-string v1, "\u5468\u516d"

    const/4 v2, 0x6

    aput-object v1, v0, v2

    sput-object v0, Lcom/dsh/shiguang/apps/DdWidget;->WEEK:[Ljava/lang/String;

    return-void
.end method

.method public constructor <init>()V
    .registers 1

    .line 21
    invoke-direct {p0}, Landroid/appwidget/AppWidgetProvider;-><init>()V

    return-void
.end method

.method static build(Landroid/content/Context;I)Landroid/widget/RemoteViews;
    .registers 27

    .line 159
    const/4 v1, 0x0

    const/4 v2, 0x1

    move/from16 v0, p1

    if-ne v0, v2, :cond_8

    const/4 v3, 0x1

    goto :goto_9

    :cond_8
    const/4 v3, 0x0

    .line 160
    :goto_9
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v4

    .line 161
    const/16 v0, 0xb

    invoke-virtual {v4, v0, v1}, Ljava/util/Calendar;->set(II)V

    .line 162
    const/16 v0, 0xc

    invoke-virtual {v4, v0, v1}, Ljava/util/Calendar;->set(II)V

    .line 163
    const/16 v0, 0xd

    invoke-virtual {v4, v0, v1}, Ljava/util/Calendar;->set(II)V

    .line 164
    const/16 v5, 0xe

    invoke-virtual {v4, v5, v1}, Ljava/util/Calendar;->set(II)V

    .line 166
    invoke-static/range {p0 .. p0}, Lcom/dsh/shiguang/apps/DdWidget;->loadData(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v0

    .line 167
    nop

    .line 168
    nop

    .line 169
    nop

    .line 170
    nop

    .line 171
    const-string v6, "\n"

    invoke-virtual {v0, v6}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v6

    .line 172
    const/4 v0, 0x0

    const-string v7, ""

    const v8, 0x7fffffff

    move-object v8, v0

    move-object v9, v8

    move-object v13, v7

    const v10, 0x7fffffff

    const/4 v11, 0x0

    const/4 v12, 0x1

    :goto_3d
    array-length v0, v6

    const/4 v14, 0x2

    if-ge v11, v0, :cond_fa

    .line 173
    aget-object v0, v6, v11

    const-string v15, "\\|"

    invoke-virtual {v0, v15}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    .line 174
    array-length v15, v0

    if-lt v15, v14, :cond_ec

    aget-object v15, v0, v1

    invoke-virtual {v15}, Ljava/lang/String;->length()I

    move-result v15

    const/16 v16, 0x1

    const/16 v2, 0x8

    if-eq v15, v2, :cond_5c

    move-object/from16 v18, v6

    goto/16 :goto_f0

    .line 177
    :cond_5c
    :try_start_5c
    aget-object v15, v0, v1

    const/4 v14, 0x4

    invoke-virtual {v15, v1, v14}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v15

    invoke-static {v15}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v18

    .line 178
    aget-object v15, v0, v1

    const/16 v24, 0x0

    const/4 v1, 0x6

    invoke-virtual {v15, v14, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v14

    invoke-static {v14}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v14

    .line 179
    aget-object v15, v0, v24

    invoke-virtual {v15, v1, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v20
    :try_end_7e
    .catch Ljava/lang/NumberFormatException; {:try_start_5c .. :try_end_7e} :catch_e8

    .line 182
    nop

    .line 183
    array-length v1, v0

    const/4 v2, 0x3

    if-le v1, v2, :cond_8a

    aget-object v1, v0, v2

    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v1

    goto :goto_8c

    :cond_8a
    const-string v1, "b"

    :goto_8c
    const-string v2, "f"

    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    .line 184
    xor-int/lit8 v1, v1, 0x1

    if-ne v3, v1, :cond_99

    move-object/from16 v18, v6

    goto :goto_f0

    .line 185
    :cond_99
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v17

    .line 186
    add-int/lit8 v19, v14, -0x1

    const/16 v22, 0x0

    const/16 v23, 0x0

    const/16 v21, 0x0

    invoke-virtual/range {v17 .. v23}, Ljava/util/Calendar;->set(IIIIII)V

    .line 187
    move-object/from16 v2, v17

    const/4 v14, 0x0

    invoke-virtual {v2, v5, v14}, Ljava/util/Calendar;->set(II)V

    .line 188
    invoke-virtual {v2}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v14

    invoke-virtual {v4}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v17

    sub-long v14, v14, v17

    const-wide/32 v17, 0x5265c00

    div-long v14, v14, v17

    .line 189
    const-wide/16 v17, 0x0

    cmp-long v19, v14, v17

    if-ltz v19, :cond_e5

    move-object/from16 v18, v6

    int-to-long v5, v10

    cmp-long v19, v14, v5

    if-lez v19, :cond_cb

    goto :goto_f0

    .line 190
    :cond_cb
    long-to-int v5, v14

    .line 191
    aget-object v6, v0, v16

    invoke-virtual {v6}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v6

    .line 192
    array-length v8, v0

    const/4 v9, 0x2

    if-le v8, v9, :cond_de

    aget-object v0, v0, v9

    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v0

    move-object v13, v0

    goto :goto_df

    :cond_de
    move-object v13, v7

    .line 193
    :goto_df
    nop

    .line 194
    move v12, v1

    move-object v9, v2

    move v10, v5

    move-object v8, v6

    goto :goto_f0

    .line 189
    :cond_e5
    move-object/from16 v18, v6

    goto :goto_f0

    .line 180
    :catch_e8
    move-exception v0

    move-object/from16 v18, v6

    .line 181
    goto :goto_f0

    .line 174
    :cond_ec
    move-object/from16 v18, v6

    const/16 v16, 0x1

    .line 172
    :goto_f0
    add-int/lit8 v11, v11, 0x1

    move-object/from16 v6, v18

    const/4 v1, 0x0

    const/4 v2, 0x1

    const/16 v5, 0xe

    goto/16 :goto_3d

    .line 197
    :cond_fa
    const/16 v16, 0x1

    new-instance v1, Landroid/widget/RemoteViews;

    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v0

    const v2, 0x7f030000

    invoke-direct {v1, v0, v2}, Landroid/widget/RemoteViews;-><init>(Ljava/lang/String;I)V

    .line 198
    const v0, 0x1020016

    const v2, 0x1020015

    const v4, 0x1020014

    if-nez v8, :cond_12d

    .line 199
    const-string v5, "\u62fe\u5149"

    invoke-virtual {v1, v4, v5}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 200
    if-eqz v3, :cond_11c

    const-string v4, "\u8282\u65e5"

    goto :goto_11e

    :cond_11c
    const-string v4, "\u751f\u65e5"

    :goto_11e
    invoke-virtual {v1, v2, v4}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 201
    if-eqz v3, :cond_126

    const-string v2, "\u6253\u5f00\u62fe\u5149\u6dfb\u52a0\u8282\u65e5"

    goto :goto_128

    :cond_126
    const-string v2, "\u6253\u5f00\u62fe\u5149\u6dfb\u52a0\u751f\u65e5"

    :goto_128
    invoke-virtual {v1, v0, v2}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    goto/16 :goto_22e

    .line 203
    :cond_12d
    if-nez v10, :cond_157

    const-string v3, "\u4eca\u5929\u662f "

    new-instance v5, Ljava/lang/StringBuilder;

    if-eqz v12, :cond_147

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " \u7684\u751f\u65e5"

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    goto :goto_152

    :cond_147
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    :goto_152
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    goto :goto_180

    .line 204
    :cond_157
    const-string v3, "\u8ddd "

    new-instance v5, Ljava/lang/StringBuilder;

    if-eqz v12, :cond_16b

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " \u751f\u65e5\u8fd8\u6709"

    goto :goto_178

    :cond_16b
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " \u8fd8\u6709"

    :goto_178
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    .line 205
    :goto_180
    invoke-static {v10}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v5

    .line 206
    new-instance v6, Landroid/text/SpannableString;

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    const-string v11, "\u5929"

    invoke-virtual {v8, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    invoke-direct {v6, v8}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 207
    new-instance v8, Landroid/text/style/RelativeSizeSpan;

    const v11, 0x3eae147b    # 0.34f

    invoke-direct {v8, v11}, Landroid/text/style/RelativeSizeSpan;-><init>(F)V

    invoke-virtual {v5}, Ljava/lang/String;->length()I

    move-result v5

    invoke-virtual {v6}, Landroid/text/SpannableString;->length()I

    move-result v11

    const/16 v14, 0x21

    invoke-virtual {v6, v8, v5, v11, v14}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    .line 208
    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    const/4 v8, 0x2

    invoke-virtual {v9, v8}, Ljava/util/Calendar;->get(I)I

    move-result v8

    add-int/lit8 v8, v8, 0x1

    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v8, "\u6708"

    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    const/4 v8, 0x5

    invoke-virtual {v9, v8}, Ljava/util/Calendar;->get(I)I

    move-result v8

    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v8, "\u65e5 "

    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    sget-object v8, Lcom/dsh/shiguang/apps/DdWidget;->WEEK:[Ljava/lang/String;

    .line 209
    const/4 v11, 0x7

    invoke-virtual {v9, v11}, Ljava/util/Calendar;->get(I)I

    move-result v9

    add-int/lit8 v9, v9, -0x1

    aget-object v8, v8, v9

    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    .line 210
    if-nez v10, :cond_202

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    if-eqz v12, :cond_1f5

    const-string v9, "\u751f\u65e5\u5feb\u4e50 "

    goto :goto_1f6

    :cond_1f5
    move-object v9, v7

    :goto_1f6
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    .line 211
    :cond_202
    invoke-virtual {v13}, Ljava/lang/String;->length()I

    move-result v8

    if-lez v8, :cond_225

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v8, " \u00b7 "

    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v8, "\u519c\u5386"

    invoke-virtual {v13, v8, v7}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    .line 212
    :cond_225
    invoke-virtual {v1, v4, v3}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 213
    invoke-virtual {v1, v2, v6}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 214
    invoke-virtual {v1, v0, v5}, Landroid/widget/RemoteViews;->setTextViewText(ILjava/lang/CharSequence;)V

    .line 217
    :goto_22e
    :try_start_22e
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    move-result-object v0

    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/content/pm/PackageManager;->getLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    .line 218
    if-eqz v0, :cond_24f

    .line 219
    const/high16 v2, 0x10000000

    invoke-virtual {v0, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 220
    const/high16 v2, 0xc000000

    const/4 v14, 0x0

    move-object/from16 v3, p0

    invoke-static {v3, v14, v0, v2}, Landroid/app/PendingIntent;->getActivity(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object v0

    .line 222
    const/high16 v2, 0x1020000

    invoke-virtual {v1, v2, v0}, Landroid/widget/RemoteViews;->setOnClickPendingIntent(ILandroid/app/PendingIntent;)V
    :try_end_24f
    .catchall {:try_start_22e .. :try_end_24f} :catchall_250

    .line 225
    :cond_24f
    goto :goto_251

    .line 224
    :catchall_250
    move-exception v0

    .line 226
    :goto_251
    return-object v1
.end method

.method static loadData(Landroid/content/Context;)Ljava/lang/String;
    .registers 8

    .line 136
    const/16 v0, 0x8

    :try_start_2
    new-instance v1, Ljava/io/File;

    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object v2

    const-string v3, "dday.txt"

    invoke-direct {v1, v2, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 137
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    move-result v2

    if-eqz v2, :cond_57

    invoke-virtual {v1}, Ljava/io/File;->length()J

    move-result-wide v2

    const-wide/16 v4, 0x8

    cmp-long v6, v2, v4

    if-lez v6, :cond_57

    .line 138
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 139
    new-instance v3, Ljava/io/BufferedReader;

    new-instance v4, Ljava/io/InputStreamReader;

    new-instance v5, Ljava/io/FileInputStream;

    invoke-direct {v5, v1}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V

    const-string v1, "UTF-8"

    invoke-direct {v4, v5, v1}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/lang/String;)V

    invoke-direct {v3, v4}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V

    .line 141
    :cond_33
    :goto_33
    invoke-virtual {v3}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_49

    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v4

    if-lez v4, :cond_33

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const/16 v4, 0xa

    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto :goto_33

    .line 142
    :cond_49
    invoke-virtual {v3}, Ljava/io/BufferedReader;->close()V

    .line 143
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->length()I

    move-result v1

    if-le v1, v0, :cond_57

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0
    :try_end_56
    .catchall {:try_start_2 .. :try_end_56} :catchall_58

    return-object p0

    .line 146
    :cond_57
    goto :goto_59

    .line 145
    :catchall_58
    move-exception v1

    .line 149
    :goto_59
    :try_start_59
    const-string v1, "oa"

    .line 150
    const/4 v2, 0x0

    invoke-virtual {p0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    .line 151
    const-string v1, "user"

    const/4 v2, 0x0

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    .line 152
    if-eqz p0, :cond_78

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v1

    if-le v1, v0, :cond_78

    const/16 v0, 0x7c

    invoke-virtual {p0, v0}, Ljava/lang/String;->indexOf(I)I

    move-result v0
    :try_end_75
    .catchall {:try_start_59 .. :try_end_75} :catchall_79

    if-lez v0, :cond_78

    return-object p0

    .line 154
    :cond_78
    goto :goto_7a

    .line 153
    :catchall_79
    move-exception p0

    .line 155
    :goto_7a
    const-string p0, ""

    return-object p0
.end method

.method private static pi(Landroid/content/Context;I)Landroid/app/PendingIntent;
    .registers 4

    .line 41
    new-instance v0, Landroid/content/Intent;

    const-class v1, Lcom/dsh/shiguang/apps/DdWidget;

    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 42
    const-string v1, "com.dsh.shiguang.apps.REFRESH"

    invoke-virtual {v0, v1}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 43
    const/high16 v1, 0xc000000

    invoke-static {p0, p1, v0, v1}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p0

    return-object p0
.end method

.method static refreshAll(Landroid/content/Context;)V
    .registers 3

    .line 72
    const/4 v0, 0x0

    const-class v1, Lcom/dsh/shiguang/apps/DdWidget;

    invoke-static {p0, v0, v1}, Lcom/dsh/shiguang/apps/DdWidget;->refreshOne(Landroid/content/Context;ILjava/lang/Class;)V

    .line 73
    const/4 v0, 0x1

    const-class v1, Lcom/dsh/shiguang/apps/DdFestivalWidget;

    invoke-static {p0, v0, v1}, Lcom/dsh/shiguang/apps/DdWidget;->refreshOne(Landroid/content/Context;ILjava/lang/Class;)V

    .line 74
    return-void
.end method

.method private static refreshOne(Landroid/content/Context;ILjava/lang/Class;)V
    .registers 5
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/content/Context;",
            "I",
            "Ljava/lang/Class<",
            "*>;)V"
        }
    .end annotation

    .line 78
    :try_start_0
    invoke-static {p0}, Landroid/appwidget/AppWidgetManager;->getInstance(Landroid/content/Context;)Landroid/appwidget/AppWidgetManager;

    move-result-object v0

    .line 79
    new-instance v1, Landroid/content/ComponentName;

    invoke-direct {v1, p0, p2}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {v0, v1}, Landroid/appwidget/AppWidgetManager;->getAppWidgetIds(Landroid/content/ComponentName;)[I

    move-result-object p2

    .line 80
    if-eqz p2, :cond_24

    array-length v1, p2

    if-nez v1, :cond_13

    goto :goto_24

    .line 81
    :cond_13
    invoke-static {p0, p1}, Lcom/dsh/shiguang/apps/DdWidget;->build(Landroid/content/Context;I)Landroid/widget/RemoteViews;

    move-result-object p0

    .line 82
    const/4 p1, 0x0

    :goto_18
    array-length v1, p2

    if-ge p1, v1, :cond_23

    aget v1, p2, p1

    invoke-virtual {v0, v1, p0}, Landroid/appwidget/AppWidgetManager;->updateAppWidget(ILandroid/widget/RemoteViews;)V
    :try_end_20
    .catchall {:try_start_0 .. :try_end_20} :catchall_25

    add-int/lit8 p1, p1, 0x1

    goto :goto_18

    .line 84
    :cond_23
    goto :goto_26

    .line 80
    :cond_24
    :goto_24
    return-void

    .line 83
    :catchall_25
    move-exception p0

    .line 85
    :goto_26
    return-void
.end method

.method static schedule(Landroid/content/Context;)V
    .registers 9

    .line 50
    :try_start_0
    const-string v0, "alarm"

    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    move-object v1, v0

    check-cast v1, Landroid/app/AlarmManager;

    .line 51
    if-nez v1, :cond_c

    return-void

    .line 52
    :cond_c
    nop

    .line 53
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    const-wide/32 v4, 0x1d4c0

    add-long/2addr v2, v4

    const v0, 0x5d0001

    invoke-static {p0, v0}, Lcom/dsh/shiguang/apps/DdWidget;->pi(Landroid/content/Context;I)Landroid/app/PendingIntent;

    move-result-object v7

    .line 52
    move-wide v3, v2

    const/4 v2, 0x1

    const-wide/32 v5, 0x493e0

    invoke-virtual/range {v1 .. v7}, Landroid/app/AlarmManager;->setInexactRepeating(IJJLandroid/app/PendingIntent;)V

    .line 54
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    .line 55
    const/16 v2, 0xe

    const/4 v3, 0x0

    invoke-virtual {v0, v2, v3}, Ljava/util/Calendar;->set(II)V

    .line 56
    const/16 v2, 0xb

    invoke-virtual {v0, v2, v3}, Ljava/util/Calendar;->set(II)V

    .line 57
    const/16 v2, 0xc

    invoke-virtual {v0, v2, v3}, Ljava/util/Calendar;->set(II)V

    .line 58
    const/16 v2, 0xd

    const/16 v4, 0x14

    invoke-virtual {v0, v2, v4}, Ljava/util/Calendar;->set(II)V

    .line 59
    const/4 v2, 0x5

    const/4 v4, 0x1

    invoke-virtual {v0, v2, v4}, Ljava/util/Calendar;->add(II)V

    .line 60
    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v5
    :try_end_48
    .catchall {:try_start_0 .. :try_end_48} :catchall_5c

    .line 62
    const v2, 0x5d0002

    :try_start_4b
    invoke-static {p0, v2}, Lcom/dsh/shiguang/apps/DdWidget;->pi(Landroid/content/Context;I)Landroid/app/PendingIntent;

    move-result-object v0

    invoke-virtual {v1, v3, v5, v6, v0}, Landroid/app/AlarmManager;->setExactAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V
    :try_end_52
    .catchall {:try_start_4b .. :try_end_52} :catchall_53

    .line 65
    goto :goto_5b

    .line 63
    :catchall_53
    move-exception v0

    .line 64
    :try_start_54
    invoke-static {p0, v2}, Lcom/dsh/shiguang/apps/DdWidget;->pi(Landroid/content/Context;I)Landroid/app/PendingIntent;

    move-result-object p0

    invoke-virtual {v1, v4, v5, v6, p0}, Landroid/app/AlarmManager;->set(IJLandroid/app/PendingIntent;)V
    :try_end_5b
    .catchall {:try_start_54 .. :try_end_5b} :catchall_5c

    .line 67
    :goto_5b
    goto :goto_5d

    .line 66
    :catchall_5c
    move-exception v0

    .line 68
    :goto_5d
    return-void
.end method


# virtual methods
.method protected mode()I
    .registers 2

    .line 37
    const/4 v0, 0x0

    return v0
.end method

.method public onDisabled(Landroid/content/Context;)V
    .registers 6

    .line 111
    :try_start_0
    invoke-static {p1}, Landroid/appwidget/AppWidgetManager;->getInstance(Landroid/content/Context;)Landroid/appwidget/AppWidgetManager;

    move-result-object v0

    .line 112
    new-instance v1, Landroid/content/ComponentName;

    const-class v2, Lcom/dsh/shiguang/apps/DdWidget;

    invoke-direct {v1, p1, v2}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {v0, v1}, Landroid/appwidget/AppWidgetManager;->getAppWidgetIds(Landroid/content/ComponentName;)[I

    move-result-object v1

    array-length v1, v1

    new-instance v2, Landroid/content/ComponentName;

    const-class v3, Lcom/dsh/shiguang/apps/DdFestivalWidget;

    invoke-direct {v2, p1, v3}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 113
    invoke-virtual {v0, v2}, Landroid/appwidget/AppWidgetManager;->getAppWidgetIds(Landroid/content/ComponentName;)[I

    move-result-object v0

    array-length v0, v0

    add-int/2addr v1, v0

    .line 114
    if-lez v1, :cond_20

    return-void

    .line 115
    :cond_20
    const-string v0, "alarm"

    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/app/AlarmManager;

    .line 116
    if-eqz v0, :cond_3e

    .line 117
    const v1, 0x5d0001

    invoke-static {p1, v1}, Lcom/dsh/shiguang/apps/DdWidget;->pi(Landroid/content/Context;I)Landroid/app/PendingIntent;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/app/AlarmManager;->cancel(Landroid/app/PendingIntent;)V

    .line 118
    const v1, 0x5d0002

    invoke-static {p1, v1}, Lcom/dsh/shiguang/apps/DdWidget;->pi(Landroid/content/Context;I)Landroid/app/PendingIntent;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/app/AlarmManager;->cancel(Landroid/app/PendingIntent;)V
    :try_end_3e
    .catchall {:try_start_0 .. :try_end_3e} :catchall_3f

    .line 121
    :cond_3e
    goto :goto_40

    .line 120
    :catchall_3f
    move-exception p1

    .line 122
    :goto_40
    return-void
.end method

.method public onEnabled(Landroid/content/Context;)V
    .registers 2

    .line 104
    invoke-static {p1}, Lcom/dsh/shiguang/apps/DdWidget;->schedule(Landroid/content/Context;)V

    .line 105
    invoke-static {p1}, Lcom/dsh/shiguang/apps/DdWidget;->refreshAll(Landroid/content/Context;)V

    .line 106
    return-void
.end method

.method public onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .registers 5

    .line 89
    if-nez p2, :cond_4

    const/4 v0, 0x0

    goto :goto_8

    :cond_4
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    move-result-object v0

    .line 90
    :goto_8
    const-string v1, "com.dsh.shiguang.apps.REFRESH"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_17

    .line 91
    invoke-static {p1}, Lcom/dsh/shiguang/apps/DdWidget;->refreshAll(Landroid/content/Context;)V

    .line 92
    invoke-static {p1}, Lcom/dsh/shiguang/apps/DdWidget;->schedule(Landroid/content/Context;)V

    .line 93
    return-void

    .line 95
    :cond_17
    invoke-super {p0, p1, p2}, Landroid/appwidget/AppWidgetProvider;->onReceive(Landroid/content/Context;Landroid/content/Intent;)V

    .line 96
    const-string p2, "android.appwidget.action.APPWIDGET_UPDATE"

    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-nez p2, :cond_2a

    .line 97
    const-string p2, "android.appwidget.action.APPWIDGET_ENABLED"

    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-eqz p2, :cond_2d

    .line 98
    :cond_2a
    invoke-static {p1}, Lcom/dsh/shiguang/apps/DdWidget;->schedule(Landroid/content/Context;)V

    .line 100
    :cond_2d
    return-void
.end method

.method public onUpdate(Landroid/content/Context;Landroid/appwidget/AppWidgetManager;[I)V
    .registers 7

    .line 127
    :try_start_0
    invoke-virtual {p0}, Lcom/dsh/shiguang/apps/DdWidget;->mode()I

    move-result v0

    invoke-static {p1, v0}, Lcom/dsh/shiguang/apps/DdWidget;->build(Landroid/content/Context;I)Landroid/widget/RemoteViews;

    move-result-object v0

    .line 128
    const/4 v1, 0x0

    :goto_9
    array-length v2, p3

    if-ge v1, v2, :cond_14

    aget v2, p3, v1

    invoke-virtual {p2, v2, v0}, Landroid/appwidget/AppWidgetManager;->updateAppWidget(ILandroid/widget/RemoteViews;)V
    :try_end_11
    .catchall {:try_start_0 .. :try_end_11} :catchall_15

    add-int/lit8 v1, v1, 0x1

    goto :goto_9

    .line 130
    :cond_14
    goto :goto_16

    .line 129
    :catchall_15
    move-exception p2

    .line 131
    :goto_16
    invoke-static {p1}, Lcom/dsh/shiguang/apps/DdWidget;->schedule(Landroid/content/Context;)V

    .line 132
    return-void
.end method
