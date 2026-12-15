package com.lifeos.ml.llm

import android.util.Log
import java.lang.reflect.Method

/**
 * Reflection-based wrapper around Llamatik's LlamaBridge (com.llamatik.library.platform.LlamaBridge).
 *
 * Llamatik 1.10.1 is compiled with Kotlin 2.2.x metadata, which the project's Kotlin 2.0.21
 * compiler cannot read at compile time. This wrapper accesses the API via Java reflection so
 * the Kotlin compiler never needs to resolve Llamatik's Kotlin types directly.
 *
 * The underlying native library (libllama_jni.so) is loaded by LlamaBridge's init block
 * (System.loadLibrary("llama_jni")), which happens when the class is first referenced.
 */
object LlamaCppBridge {
    private const val TAG = "LlamaCppBridge"

    @Volatile
    private var bridgeClass: Class<*>? = null

    @Volatile
    private var bridgeInstance: Any? = null

    private fun getBridge(): Class<*> {
        bridgeClass?.let { return it }
        val cls = Class.forName("com.llamatik.library.platform.LlamaBridge")
        bridgeClass = cls
        Log.i(TAG, "LlamaBridge class loaded: $cls")
        return cls
    }

    /**
     * LlamaBridge is a Kotlin `object` (singleton): its API methods are instance methods on
     * the INSTANCE field, NOT static. Reflectively fetch that single instance.
     */
    private fun getInstance(): Any {
        bridgeInstance?.let { return it }
        val cls = getBridge()
        val field = cls.getField("INSTANCE")
        val instance = field.get(null)
        bridgeInstance = instance
        Log.i(TAG, "LlamaBridge INSTANCE acquired: $instance")
        return instance
    }

    /** Load the native llama.cpp library. Called automatically on first API use via class init. */
    fun isAvailable(): Boolean {
        return try {
            getBridge()
            true
        } catch (e: Throwable) {
            Log.e(TAG, "LlamaBridge not available", e)
            false
        }
    }

    /**
     * Configure generation parameters.
     * Maps to LlamaBridge.updateGenerateParams(temperature, maxTokens, topP, topK, repeatPenalty,
     *   contextLength, numThreads, useMmap, flashAttention, batchSize, gpuLayers)
     */
    fun updateGenerateParams(
        temperature: Float,
        maxTokens: Int,
        topP: Float,
        topK: Int,
        repeatPenalty: Float,
        contextLength: Int,
        numThreads: Int,
        useMmap: Boolean,
        flashAttention: Boolean,
        batchSize: Int,
        gpuLayers: Int,
    ): Boolean {
        return try {
            val instance = getInstance()
            val cls = getBridge()
            val method = cls.methods.firstOrNull { m ->
                m.name == "updateGenerateParams" && m.parameterCount == 11
            } ?: run {
                Log.e(TAG, "updateGenerateParams method not found")
                return false
            }
            val result = method.invoke(instance, temperature, maxTokens, topP, topK, repeatPenalty,
                contextLength, numThreads, useMmap, flashAttention, batchSize, gpuLayers)
            (result as? Boolean) ?: true
        } catch (e: Exception) {
            Log.e(TAG, "updateGenerateParams failed", e)
            false
        }
    }

    /**
     * Load a GGUF model. Maps to LlamaBridge.initGenerateModel(modelPath): Boolean
     */
    fun initGenerateModel(modelPath: String): Boolean {
        return try {
            val instance = getInstance()
            val cls = getBridge()
            val method = cls.methods.firstOrNull { m ->
                m.name == "initGenerateModel" && m.parameterCount == 1 && m.parameterTypes[0] == String::class.java
            } ?: run {
                Log.e(TAG, "initGenerateModel method not found")
                return false
            }
            val result = method.invoke(instance, modelPath)
            (result as? Boolean) ?: false
        } catch (e: Exception) {
            Log.e(TAG, "initGenerateModel failed for $modelPath", e)
            false
        }
    }

    /**
     * One-shot generation. Maps to LlamaBridge.generate(prompt): String
     */
    fun generate(prompt: String): String {
        val instance = getInstance()
        val cls = getBridge()
        val method = cls.methods.firstOrNull { m ->
            m.name == "generate" && m.parameterCount == 1 && m.parameterTypes[0] == String::class.java
        } ?: throw NoSuchMethodException("LlamaBridge.generate(String) not found")
        val result = method.invoke(instance, prompt)
        return result as? String ?: ""
    }

    /**
     * Streaming generation via callback.
     * Maps to LlamaBridge.generateStream(prompt: String, callback: GenStream)
     *
     * GenStream is a fun interface with onDelta(text: String), onComplete(), onError(message: String).
     * We create a dynamic proxy that implements it and forwards calls to our own callback.
     */
    fun generateStream(prompt: String, onDelta: (String) -> Unit, onComplete: () -> Unit, onError: (String) -> Unit) {
        val cls = getBridge()

        // Find the GenStream interface
        val genStreamClass = Class.forName("com.llamatik.library.platform.GenStream")

        // Find generateStream method
        val streamMethod = cls.methods.firstOrNull { m ->
            m.name == "generateStream" && m.parameterCount == 2 &&
            m.parameterTypes[0] == String::class.java &&
            genStreamClass.isAssignableFrom(m.parameterTypes[1])
        } ?: throw NoSuchMethodException("LlamaBridge.generateStream(String, GenStream) not found")

        // Create a proxy implementing GenStream.
        // CRITICAL: For void methods (onDelta, onComplete, onError), the InvocationHandler
        // MUST return Java null. Kotlin's when-expression branches return the last expression,
        // so we must use explicit `return null` for each void handler branch.
        val proxy = java.lang.reflect.Proxy.newProxyInstance(
            genStreamClass.classLoader,
            arrayOf(genStreamClass),
            object : java.lang.reflect.InvocationHandler {
                override fun invoke(p: Any?, m: java.lang.reflect.Method?, a: Array<out Any?>?): Any? {
                    val name = m?.name
                    if (name == "onDelta") {
                        onDelta(a?.get(0) as? String ?: "")
                        return null
                    } else if (name == "onComplete") {
                        onComplete()
                        return null
                    } else if (name == "onError") {
                        onError(a?.get(0) as? String ?: "Unknown error")
                        return null
                    } else if (name == "toString") {
                        return "GenStreamProxy"
                    } else if (name == "hashCode") {
                        return p?.hashCode() ?: 0
                    } else if (name == "equals") {
                        return a?.get(0) === p
                    }
                    return null
                }
            }
        )

        streamMethod.invoke(getInstance(), prompt, proxy)
    }

    /**
     * Shutdown / free the model. Maps to LlamaBridge.shutdown()
     */
    fun shutdown() {
        try {
            val cls = getBridge()
            val method = cls.methods.firstOrNull { m ->
                m.name == "shutdown" && m.parameterCount == 0
            }
            method?.invoke(getInstance())
            Log.i(TAG, "LlamaBridge shutdown complete")
        } catch (e: Exception) {
            Log.e(TAG, "shutdown failed", e)
        }
    }

    /**
     * Cancel an in-progress generation. Maps to LlamaBridge.nativeCancelGenerate()
     */
    fun cancelGenerate() {
        try {
            val cls = getBridge()
            val method = cls.methods.firstOrNull { m ->
                m.name.contains("cancel", ignoreCase = true) && m.parameterCount == 0
            }
            method?.invoke(getInstance())
        } catch (e: Exception) {
            Log.w(TAG, "cancelGenerate failed", e)
        }
    }

    /**
     * One-shot generation with system/context/user — applies model's built-in chat template.
     * Maps to LlamaBridge.generateWithContext(system: String, context: String, user: String): String
     * This is the CORRECT way to use chat models — the model applies its trained template.
     */
    fun generateWithContext(system: String, context: String, user: String): String {
        val instance = getInstance()
        val cls = getBridge()
        val method = cls.methods.firstOrNull { m ->
            m.name == "generateWithContext" && m.parameterCount == 3 &&
            m.parameterTypes[0] == String::class.java &&
            m.parameterTypes[1] == String::class.java &&
            m.parameterTypes[2] == String::class.java
        } ?: throw NoSuchMethodException("LlamaBridge.generateWithContext(String, String, String) not found")

        Log.d(TAG, "generateWithContext: systemLen=${system.length}, system100='${system.take(100)}', contextLen=${context.length}, context100='${context.take(100)}', userLen=${user.length}, user100='${user.take(100)}'")

        return try {
            Log.d(TAG, "generateWithContext: invoking native method...")
            val result = method.invoke(instance, system, context, user)
            val resultStr = result as? String ?: ""
            Log.d(TAG, "generateWithContext: native returned len=${resultStr.length}, result100='${resultStr.take(100)}'")
            resultStr
        } catch (e: Exception) {
            Log.e(TAG, "generateWithContext: native invoke failed", e)
            ""
        }
    }

    /**
     * Get the model's built-in chat template (for debugging).
     * Maps to LlamaBridge.getModelChatTemplate(): String
     */
    fun getModelChatTemplate(): String? {
        return try {
            val instance = getInstance()
            val cls = getBridge()
            val method = cls.methods.firstOrNull { m ->
                m.name == "getModelChatTemplate" && m.parameterCount == 0
            }
            method?.invoke(instance) as? String
        } catch (e: Exception) {
            Log.w(TAG, "getModelChatTemplate failed", e)
            null
        }
    }

    /**
     * Get the model's finetune type (e.g., "qwen2.5", "llama3", etc.).
     * Maps to LlamaBridge.getModelFinetuneType(): String
     */
    fun getModelFinetuneType(): String? {
        return try {
            val instance = getInstance()
            val cls = getBridge()
            val method = cls.methods.firstOrNull { m ->
                m.name == "getModelFinetuneType" && m.parameterCount == 0
            }
            method?.invoke(instance) as? String
        } catch (e: Exception) {
            Log.w(TAG, "getModelFinetuneType failed", e)
            null
        }
    }

    /**
     * Streaming generation with system/context/user — applies model's built-in chat template.
     * Maps to LlamaBridge.generateWithContextStream(system: String, context: String, user: String,
     *   onDelta: (String) -> Unit, onComplete: () -> Unit, onError: (String) -> Unit)
     * This is the CORRECT way to use chat models with streaming.
     */
    fun generateWithContextStream(
        system: String,
        context: String,
        user: String,
        onDelta: (String) -> Unit,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cls = getBridge()

        // Prefer the GenStream-based overload (4 params: system, context, user, GenStream)
        // which goes through a different native code path than the 6-lambda overload.
        val genStreamMethod = cls.methods.firstOrNull { m ->
            m.name == "generateStreamWithContext" && m.parameterCount == 4 &&
            m.parameterTypes[0] == String::class.java &&
            m.parameterTypes[1] == String::class.java &&
            m.parameterTypes[2] == String::class.java &&
            m.parameterTypes[3].name == "com.llamatik.library.platform.GenStream"
        }

        Log.d(TAG, "generateWithContextStream: systemLen=${system.length}, system100='${system.take(100)}', contextLen=${context.length}, context100='${context.take(100)}', userLen=${user.length}, user100='${user.take(100)}'")

        if (genStreamMethod != null) {
            // Create a proxy implementing GenStream
            val genStreamClass = Class.forName("com.llamatik.library.platform.GenStream")
            val proxy = java.lang.reflect.Proxy.newProxyInstance(
                genStreamClass.classLoader,
                arrayOf(genStreamClass),
                object : java.lang.reflect.InvocationHandler {
                    override fun invoke(p: Any?, m: java.lang.reflect.Method?, a: Array<out Any?>?): Any? {
                        val name = m?.name
                        if (name == "onDelta") {
                            onDelta(a?.get(0) as? String ?: "")
                            return null
                        } else if (name == "onComplete") {
                            onComplete()
                            return null
                        } else if (name == "onError") {
                            onError(a?.get(0) as? String ?: "Unknown error")
                            return null
                        } else if (name == "toString") {
                            return "GenStreamProxy"
                        } else if (name == "hashCode") {
                            return p?.hashCode() ?: 0
                        } else if (name == "equals") {
                            return a?.get(0) === p
                        }
                        return null
                    }
                }
            )
            try {
                genStreamMethod.invoke(getInstance(), system, context, user, proxy)
            } catch (e: Exception) {
                Log.e(TAG, "generateWithContextStream: GenStream invoke failed", e)
            }
            return
        }

        // Fallback: 6-parameter overload (system, context, user, onDelta, onComplete, onError)
        val streamMethod = cls.methods.firstOrNull { m ->
            m.name == "generateWithContextStream" && m.parameterCount == 6 &&
            m.parameterTypes[0] == String::class.java &&
            m.parameterTypes[1] == String::class.java &&
            m.parameterTypes[2] == String::class.java
        } ?: throw NoSuchMethodException("LlamaBridge.generateWithContextStream(String, String, String, ...) not found")

        try {
            streamMethod.invoke(getInstance(), system, context, user, onDelta, onComplete, onError)
        } catch (e: Exception) {
            Log.e(TAG, "generateWithContextStream: 6-param invoke failed", e)
        }
    }
}
