package com.vajrax.platform

/** True only in the browser build; lets shared texts (such as licences) list web-only parts there alone. */
expect val isWebPlatform: Boolean
