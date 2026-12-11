.class public Lcom/dsh/shiguang/apps/DdSyncProvider;
.super Landroid/content/ContentProvider;
.source "DdSyncProvider.java"


# static fields
.field static final TAG:Ljava/lang/String; = "DdSync"

.field private static sKeeper:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;


# direct methods
.method public constructor <init>()V
    .registers 1

    .line 15
    invoke-direct {p0}, Landroid/content/ContentProvider;-><init>()V

    return-void
.end method


# virtual methods
.method public delete(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;)I
    .registers 4

    .line 44
    const/4 p1, 0x0

    return p1
.end method

.method public getType(Landroid/net/Uri;)Ljava/lang/String;
    .registers 2

    .line 42
    const/4 p1, 0x0

    return-object p1
.end method

.method public insert(Landroid/net/Uri;Landroid/content/ContentValues;)Landroid/net/Uri;
    .registers 3

    .line 43
    const/4 p1, 0x0

    return-object p1
.end method

.method public onCreate()Z
    .registers 5

    .line 22
    const-string v0, "DdSync"

    :try_start_2
    invoke-virtual {p0}, Lcom/dsh/shiguang/apps/DdSyncProvider;->getContext()Landroid/content/Context;

    move-result-object v1

    .line 23
    if-eqz v1, :cond_20

    .line 24
    const-string v2, "oa"

    const/4 v3, 0x0

    invoke-virtual {v1, v2, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object v2

    .line 26
    new-instance v3, Lcom/dsh/shiguang/apps/DdSyncProvider$1;

    invoke-direct {v3, p0, v1}, Lcom/dsh/shiguang/apps/DdSyncProvider$1;-><init>(Lcom/dsh/shiguang/apps/DdSyncProvider;Landroid/content/Context;)V

    sput-object v3, Lcom/dsh/shiguang/apps/DdSyncProvider;->sKeeper:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

    .line 32
    sget-object v1, Lcom/dsh/shiguang/apps/DdSyncProvider;->sKeeper:Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

    invoke-interface {v2, v1}, Landroid/content/SharedPreferences;->registerOnSharedPreferenceChangeListener(Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;)V

    .line 33
    const-string v1, "listener on"

    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_20
    .catchall {:try_start_2 .. :try_end_20} :catchall_21

    .line 37
    :cond_20
    goto :goto_27

    .line 35
    :catchall_21
    move-exception v1

    .line 36
    const-string v2, "init fail"

    invoke-static {v0, v2, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 38
    :goto_27
    const/4 v0, 0x1

    return v0
.end method

.method public query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;
    .registers 6

    .line 41
    const/4 p1, 0x0

    return-object p1
.end method

.method public update(Landroid/net/Uri;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I
    .registers 5

    .line 45
    const/4 p1, 0x0

    return p1
.end method
