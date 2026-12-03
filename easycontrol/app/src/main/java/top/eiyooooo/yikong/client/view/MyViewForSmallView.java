package top.eiyooooo.yikong.client.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewTreeLifecycleOwner;
import androidx.lifecycle.ViewTreeViewModelStoreOwner;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.savedstate.SavedStateRegistryOwner;
import androidx.savedstate.ViewTreeSavedStateRegistryOwner;

import top.eiyooooo.yikong.entity.AppData;

public class MyViewForSmallView extends FrameLayout {

  private MyFunctionMotionEvent onTouchHandle;

  public MyViewForSmallView(@NonNull Context context) {
    super(context);
    attachLifecycleOwner();
  }

  public MyViewForSmallView(@NonNull Context context, @Nullable AttributeSet attrs) {
    super(context, attrs);
    attachLifecycleOwner();
  }

  public MyViewForSmallView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
    super(context, attrs, defStyleAttr);
    attachLifecycleOwner();
  }

  public MyViewForSmallView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
    super(context, attrs, defStyleAttr, defStyleRes);
    attachLifecycleOwner();
  }

  private void attachLifecycleOwner() {
    LifecycleOwner owner = getContext() instanceof LifecycleOwner
      ? (LifecycleOwner) getContext()
      : AppData.activity instanceof LifecycleOwner
        ? (LifecycleOwner) AppData.activity
        : null;
    if (owner != null) ViewTreeLifecycleOwner.set(this, owner);
    if (AppData.activity instanceof SavedStateRegistryOwner) {
      ViewTreeSavedStateRegistryOwner.set(this, (SavedStateRegistryOwner) AppData.activity);
    }
    if (AppData.activity instanceof ViewModelStoreOwner) {
      ViewTreeViewModelStoreOwner.set(this, (ViewModelStoreOwner) AppData.activity);
    }
  }

  @Override
  public boolean dispatchTouchEvent(MotionEvent ev) {
    if (onTouchHandle != null) onTouchHandle.run(ev);
    return super.dispatchTouchEvent(ev);
  }

  public void setOnTouchHandle(MyFunctionMotionEvent handle) {
    onTouchHandle = handle;
  }

  public interface MyFunctionMotionEvent {
    void run(MotionEvent event);
  }
}
