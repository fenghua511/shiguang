.class Lcom/dsh/shiguang/apps/DdSyncProvider$1;
.super Ljava/lang/Object;
.source "DdSyncProvider.java"

# interfaces
.implements Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lcom/dsh/shiguang/apps/DdSyncProvider;->onCreate()Z
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lcom/dsh/shiguang/apps/DdSyncProvider;

.field final synthetic val$c:Landroid/content/Context;


# direct methods
.method constructor <init>(Lcom/dsh/shiguang/apps/DdSyncProvider;Landroid/content/Context;)V
    .registers 3
    .annotation system Ldalvik/annotation/MethodParameters;
        accessFlags = {
            0x8010,
            0x1010
        }
        names = {
            null,
            null
        }
    .end annotation

    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation

    .line 26
    iput-object p1, p0, Lcom/dsh/shiguang/apps/DdSyncProvider$1;->this$0:Lcom/dsh/shiguang/apps/DdSyncProvider;

    iput-object p2, p0, Lcom/dsh/shiguang/apps/DdSyncProvider$1;->val$c:Landroid/content/Context;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onSharedPreferenceChanged(Landroid/content/SharedPreferences;Ljava/lang/String;)V
    .registers 3

    .line 29
    if-eqz p2, :cond_a

    const-string p1, "user"

    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_16

    :cond_a
    const-string p1, "DdSync"

    const-string p2, "refresh from page"

    invoke-static {p1, p2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    iget-object p1, p0, Lcom/dsh/shiguang/apps/DdSyncProvider$1;->val$c:Landroid/content/Context;

    invoke-static {p1}, Lcom/dsh/shiguang/apps/DdWidget;->refreshAll(Landroid/content/Context;)V

    .line 30
    :cond_16
    return-void
.end method
