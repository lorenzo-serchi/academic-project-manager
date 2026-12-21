/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label;

public class LabelEventSubscriber {

  // TODO [messaging] align this old commented code

  //  private final LabelRepository labelRepository;
  //  private final TaskQueryRepository taskQueryRepository;
  //  private final IdMapper idMapper;
  //
  //  @Inject
  //  public LabelEventSubscriber(
  //      @Nonnull LabelRepository labelRepository,
  //      @Nonnull TaskQueryRepository taskQueryRepository,
  //      @Nonnull IdMapper idMapper) {
  //    this.labelRepository = labelRepository;
  //    this.taskQueryRepository = taskQueryRepository;
  //    this.idMapper = idMapper;
  //  }
  //
  //  @Produces
  //  @ApplicationScoped
  //  DomainEventHandlers eventHandlers() {
  //    return DomainEventHandlers.newBuilder()
  //        .forAggregateType(LABEL)
  //        .withSubscriberId("LabelEventSubscriber")
  //        .onEvent(LabelDeletedDto.class, this::removeDeletedLabelFromTasks)
  //        .build();
  //  }
  //
  //  void removeDeletedLabelFromTasks(@Nonnull LabelDeletedDto labelDeleted) {
  // //    final LabelId labelId =
  // //        idMapper.toDomainThrowingOnInvalid(
  // //            labelDeleted.aggregateId(), LabelId::of, LabelNotFoundException::new);
  // //    labelRepository
  // //        .loadById(labelId, NoLoadStrategy.instance(), Tombstoned.ONLY, LockType.NONE)
  // //        .ifPresent(
  // //            label ->
  // //                BatchJob.withName("removeDeletedLabelFromTasks")
  // //                    .start(
  // //                        pagination -> {
  // //                          final List<Task> tasks =
  // //                              taskQueryRepository.loadAllTasksWithLabel(labelId, pagination);
  // //                          if (tasks.isEmpty()) {
  // //                            return false;
  // //                          }
  // //                          for (Task task : tasks) {
  // //                            task.removeLabel(label);
  // //                          }
  // //                          return true;
  // //                        }));
  //  }
}
