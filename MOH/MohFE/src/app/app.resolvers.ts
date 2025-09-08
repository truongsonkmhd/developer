import { inject } from '@angular/core';
import {
    ActivatedRouteSnapshot,
    CanActivateChildFn,
    CanActivateFn,
    RouterStateSnapshot,
    UrlTree,
} from '@angular/router';
import { NavigationService } from 'app/core/navigation/navigation.service';
import { MessagesService } from 'app/layout/common/messages/messages.service';
import { NotificationsService } from 'app/layout/common/notifications/notifications.service';
import { QuickChatService } from 'app/layout/common/quick-chat/quick-chat.service';
import { ShortcutsService } from 'app/layout/common/shortcuts/shortcuts.service';
import { forkJoin, Observable, of, switchMap } from 'rxjs';
import { UserService } from './core/user/user.service';
import { user } from './mock-api/common/user/data';
import { defaultNavigation } from './mock-api/common/navigation/data';
import { FuseNavigationItem } from '@fuse/components/navigation';

export const initialDataResolver = () => {
    const messagesService = inject(MessagesService);
    const navigationService = inject(NavigationService);
    const notificationsService = inject(NotificationsService);
    const quickChatService = inject(QuickChatService);
    const shortcutsService = inject(ShortcutsService);

    // Fork join multiple API endpoint calls to wait all of them to finish
    return forkJoin([
        navigationService.get(),
        // messagesService.getAll(),
        // notificationsService.getAll(),
        // quickChatService.getChats(),
        shortcutsService.getAll(),
    ]);
};

export const appCanActivate: CanActivateFn | CanActivateChildFn = (
    route,
    state
) => {
    const _userService = inject(UserService);
    return _userService.user$.pipe(
        switchMap((value) => {
            let isCheck = value.roles.indexOf('SHARE_DATA') < 0;
            if (!isCheck) {
                window.location.href = 'ho-so/chia-se';
            }
            return of(isCheck);
        })
    );
};
