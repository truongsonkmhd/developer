import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { ApiService } from 'app/core/api/api.service';
import { Notification } from 'app/layout/common/notifications/notifications.types';
import {
    BehaviorSubject,
    map,
    Observable,
    ReplaySubject,
    switchMap,
    take,
    tap,
} from 'rxjs';

@Injectable({ providedIn: 'root' })
export class NotificationsService {
    _notifications = new BehaviorSubject<Notification[]>([]);
    _reRender = new BehaviorSubject<boolean>(false);
    _unread = new BehaviorSubject<number>(0);
    /**
     * Constructor
     */
    constructor(private _httpClient: HttpClient, private _api: ApiService) {}

    get notifications$(): Observable<Notification[]> {
        return this._notifications.asObservable();
    }
    get unread$(): Observable<number> {
        return this._unread.asObservable();
    }

    // -----------------------------------------------------------------------------------------------------
    // @ Accessors
    // -----------------------------------------------------------------------------------------------------

    /**
     * Getter for notifications
     */

    // -----------------------------------------------------------------------------------------------------
    // @ Public methods
    // -----------------------------------------------------------------------------------------------------

    /**
     * Get all notifications
     */

    /**
     * Create a notification
     *
     * @param notification
     */
    // create(notification: Notification): Observable<Notification> {
    //     return this.notifications$.pipe(
    //         take(1),
    //         switchMap((notifications) =>
    //             this._httpClient
    //                 .post<Notification>('api/common/notifications', {
    //                     notification,
    //                 })
    //                 .pipe(
    //                     map((newNotification) => {
    //                         // Update the notifications with the new notification
    //                         this._notifications.next([
    //                             ...notifications,
    //                             newNotification,
    //                         ]);

    //                         // Return the new notification from observable
    //                         return newNotification;
    //                     })
    //                 )
    //         )
    //     );
    // }

    // /**
    //  * Update the notification
    //  *
    //  * @param id
    //  * @param notification
    //  */
    // update(id: string, notification: Notification): Observable<Notification> {
    //     return this.notifications$.pipe(
    //         take(1),
    //         switchMap((notifications) =>
    //             this._httpClient
    //                 .patch<Notification>('api/common/notifications', {
    //                     id,
    //                     notification,
    //                 })
    //                 .pipe(
    //                     map((updatedNotification: Notification) => {
    //                         // Find the index of the updated notification
    //                         const index = notifications.findIndex(
    //                             (item) => item.id === id
    //                         );

    //                         // Update the notification
    //                         notifications[index] = updatedNotification;

    //                         // Update the notifications
    //                         this._notifications.next(notifications);

    //                         // Return the updated notification
    //                         return updatedNotification;
    //                     })
    //                 )
    //         )
    //     );
    // }

    // /**
    //  * Delete the notification
    //  *
    //  * @param id
    //  */
    // delete(id: string): Observable<boolean> {
    //     return this.notifications$.pipe(
    //         take(1),
    //         switchMap((notifications) =>
    //             this._httpClient
    //                 .delete<boolean>('api/common/notifications', {
    //                     params: { id },
    //                 })
    //                 .pipe(
    //                     map((isDeleted: boolean) => {
    //                         // Find the index of the deleted notification
    //                         const index = notifications.findIndex(
    //                             (item) => item.id === id
    //                         );

    //                         // Delete the notification
    //                         notifications.splice(index, 1);

    //                         // Update the notifications
    //                         this._notifications.next(notifications);

    //                         // Return the deleted status
    //                         return isDeleted;
    //                     })
    //                 )
    //         )
    //     );
    // }

    /**
     * Mark all notifications as read
     */
    // markAllAsRead(): Observable<boolean> {
    //     return this.notifications$.pipe(
    //         take(1),
    //         switchMap((notifications) =>
    //             this._httpClient
    //                 .get<boolean>('api/common/notifications/mark-all-as-read')
    //                 .pipe(
    //                     map((isUpdated: boolean) => {
    //                         // Go through all notifications and set them as read
    //                         notifications.forEach((notification, index) => {
    //                             notifications[index].isView = true;
    //                         });

    //                         // Update the notifications
    //                         this._notifications.next(notifications);

    //                         // Return the updated status
    //                         return isUpdated;
    //                     })
    //                 )
    //         )
    //     );
    // }
}
