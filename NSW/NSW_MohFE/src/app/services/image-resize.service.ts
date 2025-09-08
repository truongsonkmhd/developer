import { Injectable } from '@angular/core';
import { Observable, from } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class ImageResizeService {
    constructor() {}

    resizeBase64Image(
        base64Image: string,
        maxWidth: number,
        maxHeight: number
    ): Observable<string> {
        return from(
            this.resizeBase64ImageAsync(base64Image, maxWidth, maxHeight)
        );
    }

    private resizeBase64ImageAsync(
        base64Image: string,
        maxWidth: number,
        maxHeight: number
    ): Promise<string> {
        return new Promise<string>((resolve, reject) => {
            let img = new Image();
            img.onload = () => {
                let canvas = document.createElement('canvas');
                let width = img.width;
                let height = img.height;

                if (width > height) {
                    if (width > maxWidth) {
                        height *= maxWidth / width;
                        width = maxWidth;
                    }
                } else {
                    if (height > maxHeight) {
                        width *= maxHeight / height;
                        height = maxHeight;
                    }
                }

                canvas.width = width;
                canvas.height = height;

                let ctx = canvas.getContext('2d');
                ctx.drawImage(img, 0, 0, width, height);

                resolve(canvas.toDataURL('image/png'));
            };
            img.onerror = (error) => reject(error);
            img.src = base64Image;
        });
    }
}
