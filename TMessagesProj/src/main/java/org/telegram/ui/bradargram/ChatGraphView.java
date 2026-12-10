package org.telegram.ui.bradargram;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.LongSparseArray;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.ImageReceiver;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Minimalist interactive force-directed chat graph (Experimental).
 * Connects Person <-> Group/Channel relationships only.
 */
public class ChatGraphView extends View {

    public interface Delegate {
        void onNodeClick(long dialogId);
        void onNodeLongClick(long dialogId);
    }

    private static final class GraphNode {
        final long dialogId;
        final boolean isPerson;
        final boolean pinned;
        final boolean unread;
        final int unreadCount;
        final String title;
        final AvatarDrawable avatarDrawable = new AvatarDrawable();
        final ImageReceiver avatarImage;
        final float baseRadiusDp;
        float x;
        float y;
        float vx;
        float vy;

        GraphNode(View parent, long dialogId, boolean isPerson, boolean pinned, boolean unread, int unreadCount, String title) {
            this.dialogId = dialogId;
            this.isPerson = isPerson;
            this.pinned = pinned;
            this.unread = unread;
            this.unreadCount = unreadCount;
            this.title = title != null ? title : "";
            this.avatarImage = new ImageReceiver(parent);
            this.avatarImage.setAllowLoadingOnAttachedOnly(true);
            this.avatarImage.setRoundRadius(dp(48));
            if (pinned && unread) {
                this.baseRadiusDp = 23f;
            } else if (pinned || unread) {
                this.baseRadiusDp = 21f;
            } else {
                this.baseRadiusDp = 17.5f;
            }
        }
    }

    private static final class GraphEdge {
        final GraphNode person;
        final GraphNode chat;

        GraphEdge(GraphNode person, GraphNode chat) {
            this.person = person;
            this.chat = chat;
        }
    }

    private final int currentAccount;
    private final int classGuid;
    private final Theme.ResourcesProvider resourcesProvider;
    private final ArrayList<GraphNode> nodes = new ArrayList<>();
    private final ArrayList<GraphEdge> edges = new ArrayList<>();
    private final LongSparseArray<GraphNode> nodeById = new LongSparseArray<>();
    private final HashSet<Long> requestedCommonChats = new HashSet<>();
    private final HashSet<Long> requestedFullChats = new HashSet<>();

    private final Paint bgPaint = new Paint();
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unreadDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint labelPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF labelRect = new RectF();

    private final ScaleGestureDetector scaleDetector;
    private final GestureDetector gestureDetector;

    private Delegate delegate;
    private int paddingTopPx;
    private int paddingBottomPx;
    private boolean attached;
    private boolean cameraInitialized;

    private float panX;
    private float panY;
    private float zoom = 1.0f;
    private float lastTouchX;
    private float lastTouchY;
    private boolean isPanning;
    private int activePointerId = MotionEvent.INVALID_POINTER_ID;
    private long activeNodeId = 0L;
    private long hoveredNodeId = 0L;
    private int bgColor;
    private int textColor;
    private int accentColor;
    private boolean isDarkTheme;

    public ChatGraphView(@NonNull Context context, int currentAccount, int classGuid, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.currentAccount = currentAccount;
        this.classGuid = classGuid;
        this.resourcesProvider = resourcesProvider;

        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeCap(Paint.Cap.ROUND);
        pinRingPaint.setStyle(Paint.Style.STROKE);
        labelPaint.setTextSize(dp(11.5f));
        labelPaint.setTypeface(AndroidUtilities.getTypeface(AndroidUtilities.TYPEFACE_ROBOTO_MEDIUM));
        updateThemeColors();

        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(@NonNull ScaleGestureDetector detector) {
                float prevZoom = zoom;
                float newZoom = Math.max(0.35f, Math.min(3.5f, zoom * detector.getScaleFactor()));
                if (Math.abs(newZoom - prevZoom) > 0.0001f) {
                    float fx = detector.getFocusX();
                    float fy = detector.getFocusY();
                    float worldX = (fx - getViewportCenterX() - panX) / prevZoom;
                    float worldY = (fy - getViewportCenterY() - panY) / prevZoom;
                    zoom = newZoom;
                    panX = fx - getViewportCenterX() - worldX * zoom;
                    panY = fy - getViewportCenterY() - worldY * zoom;
                    invalidate();
                }
                return true;
            }
        });

        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapUp(@NonNull MotionEvent e) {
                GraphNode hit = findNodeAt(e.getX(), e.getY());
                activeNodeId = 0L;
                if (hit != null && delegate != null) {
                    delegate.onNodeClick(hit.dialogId);
                    invalidate();
                    return true;
                }
                invalidate();
                return false;
            }

            @Override
            public void onLongPress(@NonNull MotionEvent e) {
                GraphNode hit = findNodeAt(e.getX(), e.getY());
                if (hit != null) {
                    activeNodeId = hit.dialogId;
                    try {
                        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                    } catch (Exception ignored) {
                    }
                    invalidate();
                    if (delegate != null) {
                        delegate.onNodeLongClick(hit.dialogId);
                    }
                    postDelayed(ChatGraphView.this::clearActiveNode, 1500);
                }
            }

            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                if (findNodeAt(e.getX(), e.getY()) == null) {
                    if (zoom < 1.3f) {
                        float fx = e.getX();
                        float fy = e.getY();
                        float worldX = (fx - getViewportCenterX() - panX) / zoom;
                        float worldY = (fy - getViewportCenterY() - panY) / zoom;
                        zoom = 1.8f;
                        panX = fx - getViewportCenterX() - worldX * zoom;
                        panY = fy - getViewportCenterY() - worldY * zoom;
                    } else {
                        fitCamera();
                    }
                    invalidate();
                    return true;
                }
                return false;
            }
        });
    }
    public void setDelegate(Delegate delegate) {
        this.delegate = delegate;
    }

    public void setContentPadding(int topPx, int bottomPx) {
        if (paddingTopPx != topPx || paddingBottomPx != bottomPx) {
            boolean wasUnset = paddingTopPx == 0 && topPx > 0;
            paddingTopPx = Math.max(0, topPx);
            paddingBottomPx = Math.max(0, bottomPx);
            if (wasUnset && !nodes.isEmpty()) {
                fitCamera();
            }
            invalidate();
        }
    }

    public void updateThemeColors() {
        bgColor = Theme.getColor(Theme.key_windowBackgroundWhite, resourcesProvider);
        textColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider);
        accentColor = Theme.getColor(Theme.key_chats_unreadCounter, resourcesProvider);
        isDarkTheme = Theme.isCurrentThemeDark() || AndroidUtilities.computePerceivedBrightness(bgColor) < 0.5f;
        bgPaint.setColor(bgColor);
        invalidate();
    }

    public void clearActiveNode() {
        if (activeNodeId != 0L) {
            activeNodeId = 0L;
            invalidate();
        }
    }

    private float getViewportCenterX() {
        return getWidth() * 0.5f;
    }

    private float getViewportCenterY() {
        float availH = Math.max(1f, getHeight() - paddingTopPx - paddingBottomPx);
        return paddingTopPx + availH * 0.5f;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        for (int i = 0; i < nodes.size(); i++) {
            nodes.get(i).avatarImage.onAttachedToWindow();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        attached = false;
        for (int i = 0; i < nodes.size(); i++) {
            nodes.get(i).avatarImage.onDetachedFromWindow();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0 && !cameraInitialized && !nodes.isEmpty()) {
            fitCamera();
        }
    }
    public void setDialogs(ArrayList<TLRPC.Dialog> dialogs) {
        if (dialogs == null) {
            return;
        }
        LongSparseArray<float[]> oldPos = new LongSparseArray<>();
        for (int i = 0; i < nodes.size(); i++) {
            GraphNode n = nodes.get(i);
            oldPos.put(n.dialogId, new float[]{n.x, n.y});
            if (attached) {
                n.avatarImage.onDetachedFromWindow();
            }
        }
        nodes.clear();
        edges.clear();
        nodeById.clear();

        MessagesController mc = MessagesController.getInstance(currentAccount);
        long selfId = UserConfig.getInstance(currentAccount).getClientUserId();
        int maxNodes = Math.min(dialogs.size(), 90);
        for (int i = 0; i < maxNodes; i++) {
            TLRPC.Dialog d = dialogs.get(i);
            if (d == null || d instanceof TLRPC.TL_dialogFolder || d.id == 0) {
                continue;
            }
            boolean isUser = DialogObject.isUserDialog(d.id);
            boolean isChat = DialogObject.isChatDialog(d.id);
            if (!isUser && !isChat) {
                continue;
            }
            boolean pinned = d.pinned;
            boolean unread = d.unread_count > 0 || d.unread_mark;
            String title;
            GraphNode node;
            if (isUser) {
                TLRPC.User user = mc.getUser(d.id);
                if (user == null) continue;
                if (user.id == selfId) {
                    title = LocaleController.getString(R.string.SavedMessages);
                } else {
                    title = ContactsController.formatName(user.first_name, user.last_name);
                }
                node = new GraphNode(this, d.id, true, pinned, unread, d.unread_count, title);
                node.avatarDrawable.setInfo(currentAccount, user);
                if (UserObject.isReplyUser(user)) {
                    node.avatarDrawable.setAvatarType(AvatarDrawable.AVATAR_TYPE_REPLIES);
                    node.avatarImage.setImage(null, null, node.avatarDrawable, null, user, 0);
                } else if (UserObject.isUserSelf(user)) {
                    node.avatarDrawable.setAvatarType(AvatarDrawable.AVATAR_TYPE_SAVED);
                    node.avatarImage.setImage(null, null, node.avatarDrawable, null, user, 0);
                } else {
                    node.avatarImage.setForUserOrChat(user, node.avatarDrawable, null, true, 0, false);
                }
            } else {
                TLRPC.Chat chat = mc.getChat(-d.id);
                if (chat == null) continue;
                title = chat.title;
                node = new GraphNode(this, d.id, false, pinned, unread, d.unread_count, title);
                node.avatarDrawable.setInfo(currentAccount, chat);
                node.avatarImage.setForUserOrChat(chat, node.avatarDrawable, null, true, 0, false);
            }
            node.avatarDrawable.setRoundRadius(dp(48));
            float[] prev = oldPos.get(d.id);
            if (prev != null) {
                node.x = prev[0];
                node.y = prev[1];
            } else {
                long h = d.id * 2654435761L;
                double angle = ((h & 0xFFFF) / 65535.0) * Math.PI * 2.0;
                double dist = 70.0 + ((h >>> 16) & 0xFF) * 0.9;
                node.x = (float) (Math.cos(angle) * dist);
                node.y = (float) (Math.sin(angle) * dist);
            }
            if (attached) {
                node.avatarImage.onAttachedToWindow();
            }
            nodes.add(node);
            nodeById.put(d.id, node);
        }
        rebuildEdgesAndFetchMissing(mc, selfId);
        runForceLayout(oldPos.size() > 0 ? 45 : 95);
        if (!cameraInitialized && getWidth() > 0 && getHeight() > 0) {
            fitCamera();
        }
        invalidate();
    }
    private void rebuildEdgesAndFetchMissing(MessagesController mc, long selfId) {
        int commonLoadsScheduled = 0;
        int fullChatLoadsScheduled = 0;
        for (int i = 0; i < nodes.size(); i++) {
            GraphNode n = nodes.get(i);
            if (!n.isPerson) {
                long chatId = -n.dialogId;
                TLRPC.ChatFull full = mc.getChatFull(chatId);
                if (full != null && full.participants != null && full.participants.participants != null) {
                    for (int p = 0; p < full.participants.participants.size(); p++) {
                        TLRPC.ChatParticipant cp = full.participants.participants.get(p);
                        if (cp != null && cp.user_id != 0 && cp.user_id != selfId) {
                            GraphNode person = nodeById.get(cp.user_id);
                            if (person != null && person.isPerson) {
                                addEdgeUnique(person, n);
                            }
                        }
                    }
                } else if (fullChatLoadsScheduled < 16 && !requestedFullChats.contains(chatId)) {
                    TLRPC.Chat chat = mc.getChat(chatId);
                    if (chat != null && !ChatObject.isChannelAndNotMegaGroup(chat)) {
                        requestedFullChats.add(chatId);
                        final long cid = chatId;
                        AndroidUtilities.runOnUIThread(() -> mc.loadFullChat(cid, classGuid, false), 90L * fullChatLoadsScheduled);
                        fullChatLoadsScheduled++;
                    }
                }
                ArrayList<MessageObject> msgs = mc.dialogMessage.get(n.dialogId);
                if (msgs != null) {
                    for (int m = 0; m < msgs.size(); m++) {
                        MessageObject msg = msgs.get(m);
                        if (msg != null && msg.messageOwner != null && msg.messageOwner.from_id instanceof TLRPC.TL_peerUser) {
                            long uid = msg.messageOwner.from_id.user_id;
                            if (uid != 0 && uid != selfId) {
                                GraphNode person = nodeById.get(uid);
                                if (person != null && person.isPerson) {
                                    addEdgeUnique(person, n);
                                }
                            }
                        }
                    }
                }
            } else if (n.dialogId > 0 && n.dialogId != selfId && n.dialogId != 777000) {
                TLRPC.User user = mc.getUser(n.dialogId);
                if (user != null && !UserObject.isBot(user)) {
                    MessagesController.CommonChatsList common = mc.getCommonChats(n.dialogId, false);
                    if (common != null) {
                        for (int c = 0; c < common.chats.size(); c++) {
                            TLRPC.Chat ch = common.chats.get(c);
                            if (ch != null) {
                                GraphNode chatNode = nodeById.get(-ch.id);
                                if (chatNode != null && !chatNode.isPerson) {
                                    addEdgeUnique(n, chatNode);
                                }
                            }
                        }
                    } else if (commonLoadsScheduled < 35 && !requestedCommonChats.contains(n.dialogId)) {
                        requestedCommonChats.add(n.dialogId);
                        final long uid = n.dialogId;
                        AndroidUtilities.runOnUIThread(() -> mc.getCommonChats(uid, true), 80L * commonLoadsScheduled);
                        commonLoadsScheduled++;
                    }
                }
            }
        }
    }

    private void addEdgeUnique(GraphNode person, GraphNode chat) {
        if (person == null || chat == null || !person.isPerson || chat.isPerson) {
            return;
        }
        for (int i = 0; i < edges.size(); i++) {
            GraphEdge e = edges.get(i);
            if (e.person == person && e.chat == chat) {
                return;
            }
        }
        edges.add(new GraphEdge(person, chat));
    }

    public void onRelationsUpdated(ArrayList<TLRPC.Dialog> dialogs) {
        if (dialogs == null) return;
        edges.clear();
        rebuildEdgesAndFetchMissing(MessagesController.getInstance(currentAccount), UserConfig.getInstance(currentAccount).getClientUserId());
        runForceLayout(55);
        invalidate();
    }
    private void runForceLayout(int iterations) {
        int n = nodes.size();
        if (n == 0) return;
        float kSpring = 0.09f;
        float idealEdgeDist = dp(105);
        float minPadding = dp(34);
        float gravity = 0.008f;

        for (int iter = 0; iter < iterations; iter++) {
            float stepScale = Math.max(0.2f, 1.0f - (float) iter / iterations);
            for (int i = 0; i < n; i++) {
                GraphNode a = nodes.get(i);
                a.vx = -a.x * gravity;
                a.vy = -a.y * gravity;
            }
            for (int i = 0; i < n; i++) {
                GraphNode a = nodes.get(i);
                float ra = dp(a.baseRadiusDp);
                for (int j = i + 1; j < n; j++) {
                    GraphNode b = nodes.get(j);
                    float dx = b.x - a.x;
                    float dy = b.y - a.y;
                    float distSq = dx * dx + dy * dy;
                    if (distSq < 1f) {
                        dx = ((i & 1) == 0 ? 1f : -1f) * 2f;
                        dy = ((j & 1) == 0 ? 1f : -1f) * 2f;
                        distSq = dx * dx + dy * dy;
                    }
                    float dist = (float) Math.sqrt(distSq);
                    float minDist = ra + dp(b.baseRadiusDp) + minPadding;
                    float repulse = (minDist * minDist) / Math.max(distSq, 64f);
                    if (dist < minDist) {
                        repulse += (minDist - dist) * 0.45f;
                    } else {
                        repulse = Math.min(repulse, 12f);
                    }
                    float fx = (dx / dist) * repulse;
                    float fy = (dy / dist) * repulse;
                    a.vx -= fx;
                    a.vy -= fy;
                    b.vx += fx;
                    b.vy += fy;
                }
            }
            for (int i = 0; i < edges.size(); i++) {
                GraphEdge e = edges.get(i);
                float dx = e.chat.x - e.person.x;
                float dy = e.chat.y - e.person.y;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist > 0.5f) {
                    float f = (dist - idealEdgeDist) * kSpring;
                    float fx = (dx / dist) * f;
                    float fy = (dy / dist) * f;
                    e.person.vx += fx;
                    e.person.vy += fy;
                    e.chat.vx -= fx;
                    e.chat.vy -= fy;
                }
            }
            for (int i = 0; i < n; i++) {
                GraphNode a = nodes.get(i);
                float maxMove = dp(18) * stepScale;
                float mag = (float) Math.sqrt(a.vx * a.vx + a.vy * a.vy);
                if (mag > maxMove && mag > 0.001f) {
                    a.vx = (a.vx / mag) * maxMove;
                    a.vy = (a.vy / mag) * maxMove;
                }
                a.x += a.vx;
                a.y += a.vy;
            }
        }
    }

    public void fitCamera() {
        if (nodes.isEmpty() || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < nodes.size(); i++) {
            GraphNode n = nodes.get(i);
            float r = dp(n.baseRadiusDp + 16);
            minX = Math.min(minX, n.x - r);
            maxX = Math.max(maxX, n.x + r);
            minY = Math.min(minY, n.y - r);
            maxY = Math.max(maxY, n.y + r);
        }
        float spanW = Math.max(dp(120), maxX - minX);
        float spanH = Math.max(dp(120), maxY - minY);
        float availW = Math.max(dp(100), getWidth() - dp(32));
        float availH = Math.max(dp(100), getHeight() - paddingTopPx - paddingBottomPx - dp(32));
        zoom = Math.max(0.45f, Math.min(1.25f, Math.min(availW / spanW, availH / spanH)));
        float midX = (minX + maxX) * 0.5f;
        float midY = (minY + maxY) * 0.5f;
        panX = -midX * zoom;
        panY = -midY * zoom;
        cameraInitialized = true;
    }
    private GraphNode findNodeAt(float screenX, float screenY) {
        if (screenY < paddingTopPx || screenY > getHeight() - paddingBottomPx) {
            return null;
        }
        float cx = getViewportCenterX() + panX;
        float cy = getViewportCenterY() + panY;
        float hitPadding = dp(7);
        for (int i = nodes.size() - 1; i >= 0; i--) {
            GraphNode n = nodes.get(i);
            float sx = cx + n.x * zoom;
            float sy = cy + n.y * zoom;
            float r = dp(n.baseRadiusDp) * zoom + hitPadding;
            float dx = screenX - sx;
            float dy = screenY - sy;
            if (dx * dx + dy * dy <= r * r) {
                return n;
            }
        }
        return null;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        canvas.drawRect(0, 0, getWidth(), getHeight(), bgPaint);
        if (nodes.isEmpty()) {
            return;
        }

        int clipBottom = Math.max(paddingTopPx, getHeight() - paddingBottomPx);
        canvas.save();
        canvas.clipRect(0, paddingTopPx, getWidth(), clipBottom);

        float cx = getViewportCenterX() + panX;
        float cy = getViewportCenterY() + panY;

        int baseEdgeColor = ColorUtils.setAlphaComponent(textColor, isDarkTheme ? 0x4A : 0x36);
        int focusEdgeColor = ColorUtils.setAlphaComponent(textColor, isDarkTheme ? 0x80 : 0x64);
        edgePaint.setStrokeWidth(dpf2(1.25f));

        long focusId = activeNodeId != 0L ? activeNodeId : hoveredNodeId;
        for (int i = 0; i < edges.size(); i++) {
            GraphEdge e = edges.get(i);
            boolean focused = focusId != 0L && (e.person.dialogId == focusId || e.chat.dialogId == focusId);
            edgePaint.setColor(focused ? focusEdgeColor : baseEdgeColor);
            canvas.drawLine(cx + e.person.x * zoom, cy + e.person.y * zoom, cx + e.chat.x * zoom, cy + e.chat.y * zoom, edgePaint);
        }

        unreadDotPaint.setColor(accentColor);
        pinRingPaint.setStrokeWidth(dpf2(1.1f));
        pinRingPaint.setColor(ColorUtils.setAlphaComponent(textColor, isDarkTheme ? 0x48 : 0x36));

        for (int i = 0; i < nodes.size(); i++) {
            GraphNode n = nodes.get(i);
            float sx = cx + n.x * zoom;
            float sy = cy + n.y * zoom;
            float r = dp(n.baseRadiusDp) * zoom;
            if (sx + r < -dp(24) || sx - r > getWidth() + dp(24) || sy + r < paddingTopPx - dp(24) || sy - r > clipBottom + dp(24)) {
                continue;
            }
            int roundPx = Math.max(dp(4), Math.round(r) + 2);
            n.avatarImage.setRoundRadius(roundPx);
            n.avatarDrawable.setRoundRadius(roundPx);
            n.avatarImage.setImageCoords(sx - r, sy - r, r * 2f, r * 2f);
            n.avatarImage.draw(canvas);
            if (n.pinned) {
                canvas.drawCircle(sx, sy, r + dpf2(1.5f), pinRingPaint);
            }
            if (n.unread) {
                float dotR = Math.max(dpf2(2.8f), Math.min(dpf2(4.5f), r * 0.19f));
                float angle = (float) (-Math.PI / 4.0);
                float dx = sx + (float) Math.cos(angle) * (r * 0.86f);
                float dy = sy + (float) Math.sin(angle) * (r * 0.86f);
                canvas.drawCircle(dx, dy, dotR + dpf2(1.2f), bgPaint);
                canvas.drawCircle(dx, dy, dotR, unreadDotPaint);
            }
        }
        float zoomLabelAlpha = Math.max(0f, Math.min(1f, (zoom - 1.32f) / 0.35f));
        for (int i = 0; i < nodes.size(); i++) {
            GraphNode n = nodes.get(i);
            boolean isFocus = (n.dialogId == activeNodeId || n.dialogId == hoveredNodeId);
            float alpha = isFocus ? 1f : zoomLabelAlpha;
            if (alpha <= 0.02f || TextUtils.isEmpty(n.title)) {
                continue;
            }
            float sx = cx + n.x * zoom;
            float sy = cy + n.y * zoom;
            float r = dp(n.baseRadiusDp) * zoom;
            if (sx < -dp(80) || sx > getWidth() + dp(80) || sy < paddingTopPx - dp(40) || sy > clipBottom + dp(40)) {
                continue;
            }
            drawNodeLabel(canvas, n.title, sx, sy + r + dp(6), alpha);
        }
        canvas.restore();
    }

    private void drawNodeLabel(Canvas canvas, String title, float cx, float topY, float alpha) {
        String text = TextUtils.ellipsize(title, labelPaint, dp(125), TextUtils.TruncateAt.END).toString();
        float textW = labelPaint.measureText(text);
        float padH = dp(6);
        float padV = dp(3);
        Paint.FontMetrics fm = labelPaint.getFontMetrics();
        float textH = fm.descent - fm.ascent;
        labelRect.set(cx - textW * 0.5f - padH, topY, cx + textW * 0.5f + padH, topY + textH + padV * 2f);
        labelBgPaint.setColor(ColorUtils.setAlphaComponent(bgColor, (int) (215 * alpha)));
        canvas.drawRoundRect(labelRect, dp(6), dp(6), labelBgPaint);
        labelPaint.setColor(ColorUtils.setAlphaComponent(textColor, (int) (235 * alpha)));
        canvas.drawText(text, cx - textW * 0.5f, topY + padV - fm.ascent, labelPaint);
    }

    @Override
    public boolean onHoverEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_HOVER_EXIT) {
            if (hoveredNodeId != 0L) {
                hoveredNodeId = 0L;
                invalidate();
            }
            return false;
        }
        GraphNode hit = findNodeAt(event.getX(), event.getY());
        long next = hit != null ? hit.dialogId : 0L;
        if (next != hoveredNodeId) {
            hoveredNodeId = next;
            invalidate();
        }
        return hit != null;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            if (event.getY() < paddingTopPx || event.getY() > getHeight() - paddingBottomPx) {
                return false;
            }
            if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            GraphNode hit = findNodeAt(event.getX(), event.getY());
            activeNodeId = hit != null ? hit.dialogId : 0L;
            activePointerId = event.getPointerId(0);
            lastTouchX = event.getX();
            lastTouchY = event.getY();
            isPanning = false;
            invalidate();
        }
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_POINTER_DOWN:
                activeNodeId = 0L;
                isPanning = true;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!scaleDetector.isInProgress() && event.getPointerCount() == 1) {
                    int idx = event.findPointerIndex(activePointerId);
                    if (idx >= 0) {
                        float x = event.getX(idx);
                        float y = event.getY(idx);
                        float dx = x - lastTouchX;
                        float dy = y - lastTouchY;
                        if (isPanning || dx * dx + dy * dy > dp(4) * dp(4)) {
                            if (!isPanning) {
                                activeNodeId = 0L;
                                isPanning = true;
                            }
                            panX += dx;
                            panY += dy;
                            lastTouchX = x;
                            lastTouchY = y;
                            invalidate();
                        }
                    }
                } else if (scaleDetector.isInProgress() && event.getPointerCount() > 0) {
                    lastTouchX = event.getX(0);
                    lastTouchY = event.getY(0);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                isPanning = false;
                if (activeNodeId != 0L && event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                    activeNodeId = 0L;
                }
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                invalidate();
                break;
        }
        return true;
    }
}
