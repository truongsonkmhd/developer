import { Injectable } from '@angular/core';
import { Config } from './config.types';

@Injectable({
    providedIn: 'root',
})
export class ConfigService {
    private _config: Config;
    constructor() {}
    get config(): Config {
        return this._config;
    }
    set config(value: Config) {
        this._config = value;
    }
}
