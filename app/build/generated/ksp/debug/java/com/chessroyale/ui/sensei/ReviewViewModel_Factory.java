package com.chessroyale.ui.sensei;

import com.chessroyale.engine.DualEngineController;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class ReviewViewModel_Factory implements Factory<ReviewViewModel> {
  private final Provider<DualEngineController> enginesProvider;

  public ReviewViewModel_Factory(Provider<DualEngineController> enginesProvider) {
    this.enginesProvider = enginesProvider;
  }

  @Override
  public ReviewViewModel get() {
    return newInstance(enginesProvider.get());
  }

  public static ReviewViewModel_Factory create(Provider<DualEngineController> enginesProvider) {
    return new ReviewViewModel_Factory(enginesProvider);
  }

  public static ReviewViewModel newInstance(DualEngineController engines) {
    return new ReviewViewModel(engines);
  }
}
