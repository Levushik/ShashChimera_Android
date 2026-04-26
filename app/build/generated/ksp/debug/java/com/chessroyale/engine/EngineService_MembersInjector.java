package com.chessroyale.engine;

import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class EngineService_MembersInjector implements MembersInjector<EngineService> {
  private final Provider<DualEngineController> dualEngineProvider;

  public EngineService_MembersInjector(Provider<DualEngineController> dualEngineProvider) {
    this.dualEngineProvider = dualEngineProvider;
  }

  public static MembersInjector<EngineService> create(
      Provider<DualEngineController> dualEngineProvider) {
    return new EngineService_MembersInjector(dualEngineProvider);
  }

  @Override
  public void injectMembers(EngineService instance) {
    injectDualEngine(instance, dualEngineProvider.get());
  }

  @InjectedFieldSignature("com.chessroyale.engine.EngineService.dualEngine")
  public static void injectDualEngine(EngineService instance, DualEngineController dualEngine) {
    instance.dualEngine = dualEngine;
  }
}
